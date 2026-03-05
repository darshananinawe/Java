/*
 * @(#)Bank.java	23-April-2012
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
import java.util.HashMap;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			Bank

*  Class Description:	This class use to manage Bank details.

*  Methods List:        

    public int addBank(ArrayList bankInfo);
	
	public int checkBankExists(String bankId );
	
	public ArrayList getBankList();
	
	public ArrayList getBankDetails(String bankId, String groupId);
	
	public int modifyBank(ArrayList bankData);
	
	public int addBankBranch(ArrayList bankBranchInfo);
	
	public ArrayList getBankName(String groupId);
	
	public ArrayList getBankName(String groupId, String countryCode);
	
	public ArrayList getBankCityDetails(String groupId, String bankName, String state);
	
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered);
	
	public ArrayList bankDetails(String bankName, String city);
	
    public ArrayList getGroupCountryCurrencyBankList(String groupId);
    
    public ArrayList getBankBranchDetails(String bankId, String countryCode);
    
    public int modifyBankBranch(ArrayList branchData);
    
    public ArrayList getBankDetails(String countryCode,String state, String groupId);
    
    public ArrayList getCountryStateCityBanks(String groupId, String countryCode, String stateCode, String city);
    
    public ArrayList getCorrespondenceBankId(ArrayList fileData);
    
    public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList);

	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList);
    
    public int addGroupCorrespondenceBankAccDetails(ArrayList recordList);
    
    public ArrayList getCorrespondenceBankName(String groupId);
    
    public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails);
    
    public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList);

	public ArrayList checkIfscExists(String ifsc);
	
	public ArrayList getMinMaxAccountNo(ArrayList reqData);
	
	public ArrayList getCountryStateCityBankBranch(String groupId, String countryCode,String stateCode,String city);
    
   
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addBankAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Shankar
*/


public class Bank implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */
	
	public Bank(){

		repository = new SQLRepository();
	}
	
	public int addBank(ArrayList bankInfo)
	{  
		ArrayList quries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)bankInfo.get(12));
		try
		{
			int result = checkBankExists((String)bankInfo.get(0),(String)bankInfo.get(12));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	Bank (						");
				insQry.append("		bankId,								");  
				insQry.append("		bankName,							");  
				insQry.append("		branchName,							");  
				insQry.append("		bankMICR,							");  
				insQry.append("		registrationDate,					");  
				insQry.append("		bankcontactName,					");  
				insQry.append("		designation,						");  
				insQry.append("		emailOfficial,						");  
				insQry.append("		emailPersonal,						"); 
				insQry.append("		bankAddress,						");  
				insQry.append("		telNo,								");                      
				insQry.append("		mobile,								"); 
				insQry.append("		fax,								"); 
				insQry.append("		minAccNumberLength,					"); 
				insQry.append("		maxAccNumberLength,					"); 
				insQry.append("		branchCodeStartChar,				"); 
				insQry.append("		swiftCodeStartChar,					"); 
				insQry.append("		accNoType ) VALUES (				"); 							                                                   
				insQry.append("		 ?, ?, ?, ?," + currentdatetime + ", ?, ?, ?,?,?,?,?,?,?,?,?,?,?)");								     
				
				quries.add(insQry.toString());			 
																												                                                   
				params.add(((String)bankInfo.get(0)).toUpperCase()); 
				paramTypes.add(0);																								                                                   
				params.add((String)bankInfo.get(1)); 
				paramTypes.add(0);
				params.add((String)bankInfo.get(2)); 
				paramTypes.add(0);
				params.add((String)bankInfo.get(3));
				paramTypes.add(0);
				params.add((String)bankInfo.get(4));
				paramTypes.add(0);
				params.add((String)bankInfo.get(5));
				paramTypes.add(0);
				params.add((String)bankInfo.get(6));
				paramTypes.add(0);
				params.add((String)bankInfo.get(7));
				paramTypes.add(0);
				params.add((String)bankInfo.get(8));
				paramTypes.add(0);
				params.add((String)bankInfo.get(9));
				paramTypes.add(0);
				params.add((String)bankInfo.get(10));
				paramTypes.add(0);
				params.add((String)bankInfo.get(11));
				paramTypes.add(0);
				params.add((String)bankInfo.get(13));
				paramTypes.add(0);
				params.add((String)bankInfo.get(14));
				paramTypes.add(0);
				params.add((String)bankInfo.get(15));
				paramTypes.add(0);
				params.add((String)bankInfo.get(16));
				paramTypes.add(0);
				params.add((String)bankInfo.get(17));
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addBank : " + insQry.toString(), "Bank.java", "addBank", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankInfo.get(12));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addBank", "Bank.java", "Bank", t, Logger.CRITICAL,(String)bankInfo.get(12));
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
			Logger.log("Error in addBank", "Bank.java", "Bank", t, Logger.CRITICAL,(String)bankInfo.get(12));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;			
		}
		
		return insertResult;
	}
	
	public int checkBankExists(String bankId ,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT bankId FROM Bank WHERE upper(bankId) = upper( ? )");

		params.add(bankId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkBankExists : "+selectRecordQry.toString(), "Bank.java", "addBank", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkBankExists", "Bank.java", "addBank", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getBankList(String groupId)
	{
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		bankId,			");
		query.append("		bankName		");
		query.append(" FROM					");
		query.append("		Bank	 		");
		query.append(" WHERE isActive='Y'	");
		query.append(" ORDER BY				");
		query.append("		bankId			");

		try
		{
			//Logger.log("getActiveBankList"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query  = null;
		}

		return result;
	}
	
	public ArrayList checkBankNameExists(String groupId,String bankName, String branchName, String recvCountry)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT										");
		query.append("		a.bankId,								");
		query.append("		a.bankName,								");
		query.append("		a.originCountryCode,					");
		query.append("		a.createdDate,							");
		query.append("		b.branchCode							");
		query.append(" FROM											");
		query.append("		Bank a , bankbranch b	 				");
		query.append(" WHERE a.isActive='Y'							");
		query.append("	 and a.bankId = b.bankId   					");
		query.append("	 and b.countryCode = ?   					");
		query.append("	 and a.bankName = ?   						");
		query.append("	 and b.branchName = ?   					");
		
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(bankName);
		paramTypes.add(0);
		params.add(branchName);
		paramTypes.add(0);

		try
		{		
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkBankNameExists", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query  = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(String bankId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                   ");
		query.append("		bankId,			    ");  
		query.append("		bankName,			"); 
		query.append("		ltrim(rtrim(branchName)),	");  
		query.append("		bankMICR,			"); 
		query.append("		bankcontactName,	"); 
		query.append("		designation,		"); 
		query.append("		emailOfficial,		"); 
		query.append("		emailPersonal,		"); 
		query.append("		bankAddress,		"); 
		query.append("		telNo,			    "); 
		query.append("		mobile,				");
		query.append("		fax,				");
		query.append("		minAccNumberLength,	");
		query.append("		maxAccNumberLength,	");
		query.append("		branchCodeStartChar,");
		query.append("		swiftCodeStartChar,	");
		query.append("		accNoType			");
		query.append(" FROM						");
		query.append("		Bank				");
		query.append(" WHERE					");
		query.append("		bankId = ?			");
		
		params.add(bankId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankDetails"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyBank(ArrayList bankData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	Bank  SET			");
			updQry.append("		branchName		= ?,	");  
			updQry.append("		bankMICR		= ?,	");	 
			updQry.append("		bankcontactName	= ?,	"); 
			updQry.append("		designation		= ?,	"); 
			updQry.append("		emailOfficial	= ?,	"); 
			updQry.append("		emailPersonal	= ?,	"); 
			updQry.append("		bankAddress		= ?,	"); 
			updQry.append("		telNo			= ?,	");
			updQry.append("		mobile			= ?,	"); 
			updQry.append("		fax				= ?,	"); 
			updQry.append("		minAccNumberLength	= ?,"); 
			updQry.append("		maxAccNumberLength	= ?,"); 
			updQry.append("		branchCodeStartChar	= ?,"); 
			updQry.append("		swiftCodeStartChar	= ?,"); 
			updQry.append("		accNoType		= ?		"); 
			updQry.append(" WHERE	bankId		= ?		"); 
			
			params.add((String)bankData.get(1));
			paramTypes.add(0);
			params.add((String)bankData.get(2));
			paramTypes.add(0);
			params.add((String)bankData.get(3));
			paramTypes.add(0);
			params.add((String)bankData.get(4));
			paramTypes.add(0);
			params.add((String)bankData.get(5));
			paramTypes.add(0);
			params.add((String)bankData.get(6));
			paramTypes.add(0);
			params.add((String)bankData.get(7));
			paramTypes.add(0);
			params.add((String)bankData.get(8));
			paramTypes.add(0);
			params.add((String)bankData.get(9));
			paramTypes.add(0);
			params.add((String)bankData.get(10));
			paramTypes.add(0);
			params.add((String)bankData.get(12));
			paramTypes.add(0);
			params.add((String)bankData.get(13));
			paramTypes.add(0);
			params.add((String)bankData.get(14));
			paramTypes.add(0);
			params.add((String)bankData.get(15));
			paramTypes.add(0);
			params.add((String)bankData.get(16));
			paramTypes.add(0);
			
			params.add((String)bankData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)bankData.get(11));					
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyBank", "Bank.java", "Bank", t, Logger.CRITICAL,(String)bankData.get(11));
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
	
	public int addBankBranch(ArrayList bankBranchInfo)
	{  
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{	
			int result = checkIfIFSCExists((String)bankBranchInfo.get(2),(String)bankBranchInfo.get(8),(String)bankBranchInfo.get(13));

			if (result != -9)
			{
				
				insQry.append(" INSERT INTO	BankBranch (				");
				insQry.append("		bankId,								");  //0
				insQry.append("		bankName,							");  //1
				insQry.append("		countryCode,						");  //2
				insQry.append("		state,								");  //3
				insQry.append("		stateCode,							");  
				insQry.append("		city,								");  //4
				insQry.append("		cityCode,							");  //5
				insQry.append("		district,							");  //6
				insQry.append("		ifscCode,							");  //7
				insQry.append("		micrCode,							");  //8
				insQry.append("		branchName,							");  //9                     
				insQry.append("		branchAddress,						"); //10
				insQry.append("		contact ) VALUES (				    "); //11						                                                   
				insQry.append("		 ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?,?,?)	");								     
																													
				quries.add(insQry.toString());																 																												  																																										                                                   
				params.add((String)bankBranchInfo.get(0)); 
				paramTypes.add(0);																								                                                   
				params.add((String)bankBranchInfo.get(1)); 
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(2)); 
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(3));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(4));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(5));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(6));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(7));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(8));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(9));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(10));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(11));
				paramTypes.add(0);
				params.add((String)bankBranchInfo.get(12));
				paramTypes.add(0);
					
				try 
				{
					//Logger.log("addBankBranch : " + insQry.toString(), "BankBranch.java", "BankBranch", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankBranchInfo.get(13));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,(String)bankBranchInfo.get(13));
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
			Logger.log("Error in addBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,(String)bankBranchInfo.get(13));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return insertResult;
	}
	
	public ArrayList getBankName(String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT  DISTINCT			"); 
			selectQry.append("			a.bankId ,			"); 
			selectQry.append("			a.bankName			"); 
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND 	(b.isActive ='Y' OR	b.isActive is null )	");
			selectQry.append("	AND		b.bankType ='D'		");
			selectQry.append("	ORDER BY bankName			"); 
		
			params.add(groupId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getBankName(String groupId, String countryCode, String keyword)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT  DISTINCT			"); 
			selectQry.append("			a.bankId ,			"); 
			selectQry.append("			a.bankName,			"); 
			selectQry.append("			b.isSameBank		"); 
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND		b.CountryCode = ?	");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType ='D'		");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(countryCode);
			paramTypes.add(0);
			
			if(!"".equals(keyword))
			{
				selectQry.append(" AND  a.bankName LIKE ?	");
		
				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	ORDER BY bankName			"); 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}

	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public ArrayList getBankCityDetails(String groupId, String bankName, String state, String city)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT	DISTINCT	    		"); 
			selectQry.append("  	RTRIM(LTRIM(a.city))		"); // 0 
			selectQry.append(" FROM					    		");
			selectQry.append("  	BankBranch	a,      		");
			selectQry.append("  	GroupBanks	b       		");
			selectQry.append(" WHERE				    		");
			selectQry.append("  	a.bankName 	= ?      		");
			
			if(state != null && !state.equals(""))
			{
				selectQry.append(" AND 	a.state	 	= ?        	");
			}
			
			if(city != null && !city.equals(""))
			{
				selectQry.append(" AND 	a.city	 	like ?       ");
			}
			
			selectQry.append(" AND 	b.groupId 	= ?       		");
			selectQry.append(" AND 	a.bankId 	= b.bankId 		");
			selectQry.append(" AND 	a.countryCode = b.countryCode ");
			selectQry.append(" AND 	b.isActive ='Y'     		");
			selectQry.append(" AND 	b.bankType ='D'     		");
			
			params.add(bankName); // 0  
			paramTypes.add(0);
			
			if(state != null && !state.equals(""))
			{
				params.add(state); // 1  
				paramTypes.add(0);
			}
			
			if(city != null && !city.equals(""))
			{
				params.add("%" + city.toUpperCase().replace("_","[_]") + "%"); 
				paramTypes.add(0);//2
			}
			
			params.add(groupId); // 3 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getBankCityDetailsForCountry(String groupId, String bankName, String state, String city,String countryCode)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			if(groupId.equals("ALN"))
			{

				selectQry.append(" SELECT	DISTINCT	    		"); 
				selectQry.append("  	RTRIM(LTRIM(b.city))		"); // 0 
				selectQry.append(" FROM					    		");
				selectQry.append("  	BankBranch	a ,city b     		");
				
	
				
				selectQry.append(" WHERE				    		");
				selectQry.append("  	a.bankId 	= ?      		");
				
				if(state != null && !state.equals(""))
				{
					selectQry.append(" AND 	a.state	 	= ?        	");
				}
				
				if(city != null && !city.equals(""))
				{
					selectQry.append(" AND 	a.city	 	like ?       ");
				}
				if(countryCode != null && !countryCode.equals(""))
				{
					selectQry.append(" AND 	a.countryCode	= ?       ");
				}
				selectQry.append(" AND 	a.cityCode=b.cityCode       		");
				selectQry.append(" AND 	a.stateCode = b.stateCode			");
				selectQry.append(" AND 	a.countryCode = b.countryCode 		");
				selectQry.append(" AND 	b.isActive ='Y'     				");		
				
				params.add(bankName); // 0  
				paramTypes.add(0);
				
				if(state != null && !state.equals(""))
				{
					params.add(state); // 1  
					paramTypes.add(0);
				}
				
				if(city != null && !city.equals(""))
				{
					params.add("%" + city.toUpperCase().replace("_","[_]") + "%"); 
					paramTypes.add(0);//2
				}
				if(countryCode != null && !countryCode.equals(""))
				{
					params.add(countryCode); // 1  
					paramTypes.add(0);
				}
				
			
			
			}
			else {
			
			selectQry.append(" SELECT	DISTINCT	    		"); 
			selectQry.append("  	RTRIM(LTRIM(a.city))		"); // 0 
			selectQry.append(" FROM					    		");
			selectQry.append("  	BankBranch	a      		");
			
			if(!groupId.equals("ALN"))
				selectQry.append("  	,GroupBanks	b       		");
			
			selectQry.append(" WHERE				    		");
			selectQry.append("  	a.bankName 	= ?      		");
			
			if(state != null && !state.equals(""))
			{
				selectQry.append(" AND 	a.state	 	= ?        	");
			}
			
			if(city != null && !city.equals(""))
			{
				selectQry.append(" AND 	a.city	 	like ?       ");
			}
			if(countryCode != null && !countryCode.equals(""))
			{
				selectQry.append(" AND 	a.countryCode	= ?       ");
			}
			
			if(!groupId.equals("ALN"))
			{
				selectQry.append(" AND 	b.groupId 	= ?       		");
				selectQry.append(" AND 	a.bankId 	= b.bankId 		");
				selectQry.append(" AND 	a.countryCode = b.countryCode ");
				selectQry.append(" AND 	b.isActive ='Y'     		");
				selectQry.append(" AND 	b.bankType ='D'     		");			
			}
			selectQry.append(" AND 	a.isActive ='Y'     		");		
			
			params.add(bankName); // 0  
			paramTypes.add(0);
			
			if(state != null && !state.equals(""))
			{
				params.add(state); // 1  
				paramTypes.add(0);
			}
			
			if(city != null && !city.equals(""))
			{
				params.add("%" + city.toUpperCase().replace("_","[_]") + "%"); 
				paramTypes.add(0);//2
			}
			if(countryCode != null && !countryCode.equals(""))
			{
				params.add(countryCode); // 1  
				paramTypes.add(0);
			}
			
			if(!groupId.equals("ALN"))
			{
				params.add(groupId); // 4 
				paramTypes.add(0);
			}
				}			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankCityDetailsForCountry", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankCityDetailsForCountry", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}

	/**
	 * This method provides functionality to get bankName, city, branchName, ifscCode from bank branch table
	 * 
	 */
	 
	public ArrayList getBranchDetails(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		String txnType = receiverInfo.size() > 6 ? (String) receiverInfo.get(6) : "";

		Logger.log("****** inside getBranchDetails() receiverInfo :"+receiverInfo, "Bank.java", "Bank", null, Logger.INFO,(String)receiverInfo.get(5));

		try
		{	
				
			selectQry.append(" SELECT	branchid 				"); // 0 
			selectQry.append("  	from BankBranch 			"); 
			selectQry.append("     where branchname=?			");
			selectQry.append("  	 and bankid=?				");
			
			params.add((String)receiverInfo.get(0)); // branchName
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // bankId
			paramTypes.add(0);
			
			if("ALN".equals((String)receiverInfo.get(5)) && "OneTxn".equals(txnType) && !"".equals((String)receiverInfo.get(2))){
				selectQry.append("  	 and cityCode = ? 		");	
				params.add((String)receiverInfo.get(2)); // citycode
				paramTypes.add(0);
			}
			
			if(!"OneTxn".equals(txnType)){
				selectQry.append("  	 and city = ? 			");	
				params.add((String)receiverInfo.get(2)); // city
				paramTypes.add(0);
			}
			
			selectQry.append("  	 and countryCode= ?			");	
			params.add((String)receiverInfo.get(3)); // countryCode
			paramTypes.add(0);
			
			if("ALN".equals((String)receiverInfo.get(5)) && "OneTxn".equals(txnType) && !"".equals((String)receiverInfo.get(4))){
				selectQry.append("  	 and stateCode = ?		");
				params.add((String)receiverInfo.get(4)); // stateCode
				paramTypes.add(0);
			}
			
			if(!"OneTxn".equals(txnType)){
				selectQry.append("  	 and state = ?			");	
				params.add((String)receiverInfo.get(4)); // state
				paramTypes.add(0);
			}
			
			try 
			{
				Logger.log("****** getBankDetails"+selectQry+ "\n params : " + params, "Bank.java", "Bank", null, Logger.INFO,(String)receiverInfo.get(5));
			
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(5));
				//Logger.log("getBankDetails"+selectQry+ "\n params : " + params+ "\n result : " + result.size(), "Bank.java", "Bank", null, Logger.INFO);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL,(String)receiverInfo.get(5));
			}
			
		}
			catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL,(String)receiverInfo.get(5));			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getBankIdDtls(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT distinct bankId 					"); // 0
			selectQry.append("   FROM BankBranch 				"); 
			selectQry.append("   WHERE branchName = ?				"); // 1-Index
			selectQry.append("     AND bankName = ?				"); // 3
			
			if(((String) receiverInfo.get(2)).equals("ALN")) {
				selectQry.append("     AND countryCode = ?			"); // 3
			}

			params.add((String)receiverInfo.get(0)); // branchName
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // bankName
			paramTypes.add(0);
			
			if(((String) receiverInfo.get(2)).equals("ALN")) {
				params.add((String)receiverInfo.get(3)); // recvCountry
				paramTypes.add(0);
			}
			
			try 
			{
				Logger.log("****** \n getBankIdDtls"+selectQry+ "\n params : " + params, "Bank.java", "Bank", null, Logger.INFO);
	
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(2));
				Logger.log("\n Inside getBankIdDtls"+selectQry+ "\n params : " + params+ "\n result : " + result.size(), "Bank.java", "Bank", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankIdDtls", "Bank.java", "Bank", t, Logger.CRITICAL,(String)receiverInfo.get(2));
			}
			
			if("ALN".equalsIgnoreCase((String)receiverInfo.get(2)))
			{
				try 
				{
				 if (result == null || result.size() == 0 || result.isEmpty()) {
				        Logger.log("No result found in BankBranch. Executing Bank Table Query", "Bank.java", "Bank", null, Logger.INFO);

				        selectQry.setLength(0);
				        params.clear();
				        paramTypes.clear();

				        selectQry.append(" SELECT bankId FROM Bank WHERE bankName = ? ");

				        params.add((String)receiverInfo.get(1)); // bankName
				        paramTypes.add(0);

				        Logger.log("Inside Bank Table Query :\n" + selectQry + "\nParams: " + params +"Fallback query result size: " + result.size(),
				                   "Bank.java", "Bank", null, Logger.INFO);

				        result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)receiverInfo.get(2));
				    }
				}
				catch (Throwable t)
				{
					Logger.log("Error in getBankIdDtls for check in Bank", "Bank.java", "Bank", t, Logger.CRITICAL,(String)receiverInfo.get(2));
				}
			}
			
		}
			catch(Throwable t)
		{
			Logger.log("Error in getBankIdDtls", "Bank.java", "Bank", t, Logger.CRITICAL,(String)receiverInfo.get(2));			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered, String bankType, String bankCode)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append("  SELECT					"); 
			//selectQry.append("		  c.bankName,		");// 0 
			selectQry.append("		  a.bankName,		");// 0 
			selectQry.append("		  a.city,			");// 1 
			selectQry.append("		  ltrim(rtrim(a.branchName)),		");// 2
			selectQry.append("		  a.ifscCode,		");// 3 
			selectQry.append("		  a.micrCode,		");// 4 
			selectQry.append("		  a.state,			");// 5 
			selectQry.append("		  a.branchAddress,	");// 6 
			selectQry.append("		  a.bankId,			");// 7
			selectQry.append("		  b.isIMPSReady,	");//8
			selectQry.append("		  b.countryCode,	");//9
			selectQry.append("		  b.bankAddress,	");//10
			selectQry.append("		  b.bankCode		");//11
			selectQry.append("  FROM					");
			selectQry.append("		  BankBranch a,		");
			selectQry.append("		  GroupBanks b		");
			//selectQry.append("		  ,bank c			");
			selectQry.append("  WHERE					");
			selectQry.append("		  b.groupId = ? 	");
			selectQry.append("	AND	  a.ifscCode = ? 	");
			selectQry.append("	AND	  a.bankId = b.bankId ");
			//selectQry.append("	AND	  b.bankId = c.bankId ");
			selectQry.append("	AND	  a.countryCode = b.countryCode ");
			selectQry.append("	AND  ( b.isActive ='Y' OR b.isActive is null ) ");
			
			if("AU".equals(groupId) || "OEQ".equals(groupId))
				selectQry.append("	AND  ( a.isActive ='Y' OR a.isActive is null ) ");
			
			params.add(groupId); // 0 
			paramTypes.add(0);
			params.add(ifscCodeEntered); // 1
			paramTypes.add(0);

			if(!"".equals(bankType))
			{
				selectQry.append("	AND	  b.bankType = ?  ");
				params.add(bankType); 
				paramTypes.add(0);
			}
			else
				selectQry.append("	AND	  b.bankType ='D'  ");
			
			if("IFR".equals(groupId) || "RRR".equals(groupId))
			{
				selectQry.append("	AND	  a.bankId = ?  ");
				params.add(bankCode); 
				paramTypes.add(0);
			}
			
			if(("AU".equals(groupId) || "OEQ".equals(groupId)) && !"".equals(bankCode))
			{
				selectQry.append("	AND	 a.countryCode = ?  ");
				params.add(bankCode); 
				paramTypes.add(0);
			}
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankDetailsforIFSC", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankDetailsforIFSC", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getRecvIbanDetails(String groupId, String recvCountryCode, String identifer)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append("  SELECT						"); 			 
			selectQry.append("		  a.countryCode,		");// 0 
			selectQry.append("		  a.identifierCode,		");// 1 
			selectQry.append("		  a.identifierName,	    ");// 2
			selectQry.append("		  a.validationType,		");// 3 
			selectQry.append("		  a.minSize,			");// 4 
			selectQry.append("		  a.maxSize,			");// 5 
			selectQry.append("		  a.isActive			");// 6 			 
			selectQry.append("  FROM						");
			selectQry.append("	CountryBankIdentifier a		");			
			selectQry.append("  WHERE						");	 
			selectQry.append("		 a.isActive ='Y' 		");
			selectQry.append("		and   a.countryCode = ? ");
			selectQry.append("	AND	  a.identifierCode =? 	");
			 
			 
			params.add(recvCountryCode); // 0
			paramTypes.add(0);
			params.add(identifer); // 1
			paramTypes.add(0);
 
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				 
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRecvIbanDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvIbanDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	public ArrayList getRecvIbanDetails(String groupId, String recvCountryCode)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append("  SELECT						"); 			 
			selectQry.append("		  a.countryCode,		");// 0 
			selectQry.append("		  a.identifierCode,		");// 1 
			selectQry.append("		  a.identifierName,	    ");// 2
			selectQry.append("		  a.validationType,		");// 3 
			selectQry.append("		  a.minSize,			");// 4 
			selectQry.append("		  a.maxSize,			");// 5 
			selectQry.append("		  a.isActive			");// 6 			 
			selectQry.append("  FROM						");
			selectQry.append("	CountryBankIdentifier a		");			
			selectQry.append("  WHERE						");	 
			selectQry.append("		 a.isActive ='Y' 		");
			selectQry.append("		and   a.countryCode = ? ");
			 
			 
			 
			params.add(recvCountryCode); // 0
			paramTypes.add(0);
			 
 
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				 
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRecvIbanDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvIbanDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getBankDetailsforIFSCAndBankName(String groupId, String ifscCodeEntered,String bankName)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			if("ALN".equals(groupId))
			{
				selectQry.append("  SELECT								"); 
				selectQry.append("		  a.bankName,					");// 0 
				selectQry.append("		  a.city,						");// 1 
				selectQry.append("		  ltrim(rtrim(a.branchName)),	");// 2
				selectQry.append("		  a.ifscCode,					");// 3 
				selectQry.append("		  a.micrCode,					");// 4 
				selectQry.append("		  a.state,						");// 5 
				selectQry.append("		  a.branchAddress,				");// 6 
				selectQry.append("		  a.bankId,						");// 7
				selectQry.append("		 '' as 'isIMPSReady',			");//8
				selectQry.append("		  a.countryCode,				");//9
				selectQry.append("		  a.bankCode1					");//10
				selectQry.append("  FROM								");
				selectQry.append("		  BankBranch a,					");
				selectQry.append("		  bank b						");
				selectQry.append("  WHERE								");
				selectQry.append("	 	  a.bankId = ? 					");
				selectQry.append("	AND	  b.bankName like ? 			");
				selectQry.append("	AND	  a.bankId = b.bankId 			");
				selectQry.append("	AND   a.isActive ='Y'  				");
				selectQry.append("	AND   b.isActive ='Y'  				");
				
				params.add(ifscCodeEntered); // 1
				paramTypes.add(0);
				params.add("%"+bankName+"%"); // 2
				paramTypes.add(0);
				
			}else {			
			
			selectQry.append("  SELECT					"); 
			selectQry.append("		  a.bankName,		");// 0 
			selectQry.append("		  a.city,			");// 1 
			selectQry.append("		  ltrim(rtrim(a.branchName)),		");// 2
			selectQry.append("		  a.ifscCode,		");// 3 
			selectQry.append("		  a.micrCode,		");// 4 
			selectQry.append("		  a.state,			");// 5 
			selectQry.append("		  a.branchAddress,	");// 6 
			selectQry.append("		  a.bankId,			");// 7
			selectQry.append("		  b.isIMPSReady,	");//8
			selectQry.append("		  b.countryCode,	");//9
			selectQry.append("		  a.bankCode1		");//10
			selectQry.append("  FROM					");
			selectQry.append("		  BankBranch a,		");
			selectQry.append("		  GroupBanks b		");
			selectQry.append("  WHERE					");
			selectQry.append("		  b.groupId = ? 	");
			selectQry.append("	AND	  a.ifscCode = ? 	");
			selectQry.append("	AND	  a.bankName like ? 	");
			selectQry.append("	AND	  a.bankId = b.bankId ");
			selectQry.append("	AND	  a.countryCode = b.countryCode ");
			selectQry.append("	AND   b.isActive ='Y'  ");
			selectQry.append("	AND	  b.bankType ='D'  ");
			
			params.add(groupId); // 0 
			paramTypes.add(0);
			params.add(ifscCodeEntered); // 1
			paramTypes.add(0);
			params.add("%"+bankName+"%"); // 2
			paramTypes.add(0);
			
			}			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankDetailsforIFSCAndBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankDetailsforIFSCAndBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getBankDetailsforTransfast(String groupId, String ifscCodeEntered,String bankName, String recvCountryCode)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {

			    selectQry.append("  SELECT				"); 
			    selectQry.append("		  a.bankName,		");// 0 
			    selectQry.append("		  a.city,			");// 1 
			    selectQry.append("		  ltrim(rtrim(a.branchName)),		");// 2
			    selectQry.append("		  a.ifscCode,		");// 3 
			    selectQry.append("		  a.micrCode,		");// 4 
			    selectQry.append("		  a.state,			");// 5 
			    selectQry.append("		  a.branchAddress,	");// 6 
			    selectQry.append("		  a.bankId,			");// 7
			    selectQry.append("		  b.isIMPSReady,	");//8
			    selectQry.append("		  b.countryCode,	");//9
			    selectQry.append("		  a.bankCode1		");//10
			    selectQry.append("  FROM					");
			    selectQry.append("		  BankBranch a		");
			    selectQry.append("  JOIN GroupBanks b ON a.bankId = b.bankId AND a.countryCode = b.countryCode ");
			    selectQry.append("  WHERE					");
			    selectQry.append("		  b.groupId = ? 	");
			    selectQry.append("	AND	 ( a.ifscCode = ?  OR	  a.bankName ILIKE ?)	");
			    selectQry.append("	AND	  a.countryCode = ?	  ");
			    selectQry.append("	AND   b.isActive ='Y'  	  ");
			    selectQry.append("	AND	  b.bankType ='D'  	  ");
			    selectQry.append("  LIMIT 1				");

			}
			else {

			    selectQry.append("  SELECT	top 1			"); 
			    selectQry.append("		  a.bankName,		");// 0 
			    selectQry.append("		  a.city,			");// 1 
			    selectQry.append("		  ltrim(rtrim(a.branchName)),		");// 2
			    selectQry.append("		  a.ifscCode,		");// 3 
			    selectQry.append("		  a.micrCode,		");// 4 
			    selectQry.append("		  a.state,			");// 5 
			    selectQry.append("		  a.branchAddress,	");// 6 
			    selectQry.append("		  a.bankId,			");// 7
			    selectQry.append("		  b.isIMPSReady,	");//8
			    selectQry.append("		  b.countryCode,	");//9
			    selectQry.append("		  a.bankCode1		");//10
			    selectQry.append("  FROM					");
			    selectQry.append("		  BankBranch a,		");
			    selectQry.append("		  GroupBanks b		");
			    selectQry.append("  WHERE					");
			    selectQry.append("		  b.groupId = ? 	");
			    selectQry.append("	AND	 ( a.ifscCode = ?  OR	  a.bankName like ?)	");
			    selectQry.append("	AND	  a.bankId = b.bankId ");
			    selectQry.append("	AND	  a.countryCode = b.countryCode ");
			    selectQry.append("	AND	  a.countryCode = ?	  ");
			    selectQry.append("	AND   b.isActive ='Y'  	  ");
			    selectQry.append("	AND	  b.bankType ='D'  	  ");
			}
			
			params.add(groupId); // 0 
			paramTypes.add(0);
			params.add(ifscCodeEntered); // 1
			paramTypes.add(0);
			params.add(bankName+"%"); // 2
			paramTypes.add(0);
			params.add(recvCountryCode); // 3
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankDetailsforIFSCAndBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankDetailsforIFSCAndBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	/**
	 * This method provides functionality to get bank city from bank branch table
	 * 
	 */
	public ArrayList bankDetails(String bankName, String city,String state,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT							"); 
			selectQry.append("  	ltrim(rtrim(branchName)),   "); // 0 
			selectQry.append("  	ifscCode					"); // 1
			selectQry.append(" FROM								");
			selectQry.append("  	BankBranch	   				");
			selectQry.append(" WHERE							");
			selectQry.append("  	bankName = ?    			");
			selectQry.append(" AND	city = ?					");
			selectQry.append(" AND	state = ?					");

			params.add(bankName); // 0 BankName
			paramTypes.add(0);
			params.add(city); // 1  city
			paramTypes.add(0);
			params.add(state); // 2  state
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in bankDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in bankDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getGroupCountryCurrencyBankList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								"); 
		query.append("		a.countryCode,					"); 
		query.append("		c.country,						"); 
		query.append("		a.currencyCode,  				"); 
		query.append("		d.currency,						"); 
		query.append("		a.bankId,						"); 
		query.append("		b.bankName    					"); 
		query.append(" FROM									"); 
		query.append("		GroupBanks a,					");  
		query.append("		Bank b,							"); 
		query.append("		Country c,						"); 
		query.append("		Currency d						"); 
		query.append(" WHERE 								"); 
		query.append("		a.bankId = b.bankId 			"); 
		query.append(" AND	a.countryCode = c.countryCode 	"); 
		query.append(" AND a.currencyCode = d.currencyCode 	"); 
		query.append(" AND a.bankType = 'D'					"); 
		query.append(" AND a.isSponserBank	= 'Y'			");
		query.append(" AND a.groupId  = ?					"); 

		params.add(groupId);
		paramTypes.add(0);


		try
		{
			//Logger.log("getGroupCountryCurrencyBankList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;	
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyCollectionBankList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT								"); 
		query.append("		a.countryCode,					"); 
		query.append("		c.country,						"); 
		query.append("		a.currencyCode,  				"); 
		query.append("		d.currency,						"); 
		query.append("		a.bankId,						"); 
		query.append("		b.bankName    					"); 
		query.append(" FROM									"); 
		query.append("		GroupBanks a,					");  
		query.append("		Bank b,							"); 
		query.append("		Country c,						"); 
		query.append("		Currency d						"); 
		query.append(" WHERE 								"); 
		query.append("		a.bankId = b.bankId 			"); 
		query.append(" AND	a.countryCode = c.countryCode 	"); 
		query.append(" AND a.currencyCode = d.currencyCode 	"); 
		query.append(" AND a.bankType = 'C'					"); 
		query.append(" AND a.isSponserBank	= 'Y'			");
		query.append(" AND a.groupId  = ?					"); 

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupCountryCurrencyCollectionBankList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyCollectionBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}

		return result;
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		state,								"); //0
		query.append(" 		stateCode,							"); //1
		query.append(" 		city,								"); //2
		query.append(" 		cityCode,							"); //3
		query.append(" 		district,							"); //4
		query.append(" 		ifscCode,							"); //5
		query.append(" 		micrCode,							"); //6
		query.append(" 		ltrim(rtrim(branchName)), 			"); //7
		query.append("		branchAddress,						"); //8
		query.append("		contact								"); //9
		query.append(" FROM 									"); 
		query.append(" 		BankBranch 							"); 
		query.append(" WHERE									");
		query.append("		bankId = ?							");
		query.append("	AND	countryCode = ?						");
	
		
		params.add(bankId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getBankBranchDetails"+query, "Bank.java", "Bank", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	public int modifyBankBranch(ArrayList branchData)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult								= -1;		

		String groupId = ""; 
		if(branchData.size() > 0)
		{
			int index = branchData.size()-1;
			groupId = (String)branchData.get(index);
		}
		
		try
		{
			for(int x=1; x < branchData.size()-1; x = x+8) 
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE	BankBranch  SET		");
				updQry.append("		district		= ?,	");  
				updQry.append("		ifscCode		= ?,	");	  
				updQry.append("		micrCode		= ?,	");  
				updQry.append("		branchName		= ?,	");  
				updQry.append("		branchAddress	= ?,	"); 
				updQry.append("		contact			= ?		");  		
				updQry.append(" WHERE	bankId		= ?		");
				updQry.append(" AND	countryCode	= ?			");
				updQry.append(" AND	ifscCode	= ?			");

			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)branchData.get(x+1));
				paramTypes.add(0);
				params.add((String)branchData.get(x+2));
				paramTypes.add(0);
				params.add((String)branchData.get(x+3));
				paramTypes.add(0);
				params.add((String)branchData.get(x+4));
				paramTypes.add(0);
				params.add((String)branchData.get(x+5));
				paramTypes.add(0);
				params.add((String)branchData.get(x+6));
				paramTypes.add(0);
				params.add((String)branchData.get(0));
				paramTypes.add(0);
				params.add((String)branchData.get(x));
				paramTypes.add(0);
				params.add((String)branchData.get(x+7));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyBankBranch: "+updQry.toString()+"\t pramas>>"+params, "Bank.java", "Bank", null, Logger.INFO);
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}
		finally
		{
			updQry 			= null;
			params 			= null;
			paramTypes 		=  null;
			paramsList 		= null;
			paramTypesList 	= null;	
		}
		return updateResult;
	}

	public ArrayList getCorrespondenceBankAccDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String bankId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT											"); 
			selectQry.append("      labelCode,									"); // 0 
			selectQry.append("      captionCode,								"); // 1 
			selectQry.append("      valueCode									"); // 2
			selectQry.append(" FROM												");
			selectQry.append("		GroupCorrBankAccDetails						");
			selectQry.append(" WHERE											");
			selectQry.append(" 		   groupId		= ?            				");
			selectQry.append(" AND	   countryCode	= ?            				");
			selectQry.append(" AND	   currencyCode = ?		  					");
			selectQry.append(" AND	   sendModeCode = ?	          				");
			selectQry.append(" AND	   bankId		= ?	  						");
			selectQry.append(" AND	   status		= 'Y'  						");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(countryCode); 
			paramTypes.add(0);
			params.add(currencyCode); 
			paramTypes.add(0);
			params.add(sendModeCode); 
			paramTypes.add(0);
			params.add(bankId); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCorrespondenceBankAccDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrespondenceBankAccDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city,String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		state,								"); 
		query.append(" 		stateCode,							"); 
		query.append(" 		city,								"); 
		query.append(" 		cityCode,							"); 
		query.append(" 		district,							"); 
		query.append(" 		ifscCode,							"); 
		query.append(" 		micrCode,							"); 
		query.append(" 		branchName , 						"); 
		query.append("		branchAddress,						"); 
		query.append("		contact								"); 
		query.append(" FROM 									"); 
		query.append(" 		BankBranch 							"); 
		query.append(" WHERE									");
		query.append("		bankId 		= ?						");
		query.append("	AND	countryCode = ?						");
		query.append("	AND	state 		= ?						");
		query.append("	AND	city 		= ?						");	
		
		params.add(bankId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);
		params.add(city);
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankBranchDetails"+query, "BankBranch.java", "BankBranch", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}	
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city, String keyword, String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		a.state,								"); 
		query.append(" 		a.stateCode,							"); 
		query.append(" 		a.city,								"); 
		query.append(" 		a.cityCode,							"); 
		query.append(" 		a.district,							"); 
		query.append(" 		a.ifscCode,							"); 
		query.append(" 		a.micrCode,							"); 
		query.append(" 		a.branchName, 						"); 
		query.append("		a.branchAddress,						"); 
		query.append("		a.contact,							"); 
		query.append("		a.bankName,							"); 
		query.append("		a.bankId,								"); 
		query.append("		a.countryCode							");
		query.append(" FROM 										"); 
		query.append(" 		BankBranch a,							"); 
		query.append(" 		GroupBanks b							"); 
		query.append(" WHERE										");
		query.append("		a.bankId 		= ?						");
		query.append("	AND	a.countryCode = ?						");
		query.append("	AND	a.bankId = b.bankId						");
		query.append("	AND	b.groupId =  ?							");
		query.append("	AND	b.isActive =  'Y'						");
		
		if(state != null && !state.equals(""))
		{
			query.append("	AND	a.state 		= ?						");
		}
		
		if(city != null && !city.equals(""))
		{
			query.append("	AND	a.city 		= ?						");	
		}
		
		if(keyword != null && !keyword.equals(""))
		{
			query.append("	AND	a.branchName 	 LIKE  ?				");	
		}
		
		params.add(bankId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(state != null && !state.equals(""))
		{
			params.add(state);
			paramTypes.add(0);
		}
		
		if(city != null && !city.equals(""))
		{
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
			//Logger.log("getBankBranchDetails"+query, "BankBranch.java", "BankBranch", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getBankBranchDetails1(String bankId, String countryCode,String state,String city, String keyword, String groupId, String currencyCode)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		a.state,								"); 
		query.append(" 		a.stateCode,							"); 
		
		if(groupId.equals("ALN"))
		{
			query.append(" 		c.city,								"); 
			query.append(" 		c.cityCode,							"); 
		}
		else
		{
			query.append(" 		a.city,								"); 
			query.append(" 		a.cityCode,							"); 
		}
		query.append(" 		a.district,							"); 
		query.append(" 		a.ifscCode,							"); 
		query.append(" 		a.micrCode,							"); 
		query.append(" 		a.branchName, 						"); 
		query.append("		a.branchAddress,						"); 
		query.append("		a.contact,							"); 
		query.append("		a.bankName,							"); 
		query.append("		a.bankId,								"); 
		query.append("		a.countryCode							");
		query.append(" FROM 										"); 
		query.append(" 		BankBranch a							"); 
		
		if(!groupId.equals("ALN"))
			query.append(" 		,GroupBanks b						"); 
		else
			query.append(" 		,city c						"); 
		
		query.append(" WHERE										");
		
		if(null != bankId && !"".equals((bankId)))
		{
			query.append("		a.bankId 		= ?						");
			query.append("	AND	a.countryCode   = ?						");
		}
		else	
		{
			query.append("	a.countryCode = ?							");
		}
		
		if(!groupId.equals("ALN"))
		{
			query.append("	AND	a.bankId = b.bankId						");
			query.append("	AND	b.groupId =  ?							");
			query.append("	AND	b.isActive =  'Y'						");
		}
		query.append("	AND	(a.isActive =  'Y' OR a.isActive is null )					");
		if(groupId.equals("ALN"))
		{
			query.append(" AND 	a.cityCode  =  c.cityCode       		");
			query.append(" AND 	a.stateCode = c.stateCode			");
			query.append(" AND 	a.countryCode = c.countryCode 		");
		}
		
		if(!("IFR".equals(groupId) || "RRR".equals(groupId)))
		{
			if(state != null && !state.equals(""))
			{
				query.append("	AND	a.state 		= ?						");
			}
			
			if(city != null && !city.equals(""))
			{
				if(groupId.equals("ALN"))
					query.append("	AND	c.city 		= ?						");
				else
					query.append("	AND	a.city 		= ?						");	
			}
		}
		
		if(keyword != null && !keyword.equals(""))
		{
			if("IFR".equals(groupId) || "RRR".equals(groupId))
			{
				query.append("	AND	(a.branchName LIKE ? OR a.city LIKE ?)	");
			}
			else if ("FOL".equals(groupId) || "NI".equals(groupId))
			{
				query.append("	AND	a.ifscCode 	 LIKE  ?				");	
			}
			else
			{
				query.append("	AND	a.branchName 	 LIKE  ?				");	
			}
		}
		
		if(!groupId.equals("ALN") && currencyCode != null && !currencyCode.equals(""))
		{
			query.append("	and a.countryCode = b.countryCode			");	
			query.append("	and b.currencyCode=?				");	
		}
		
		if(null != bankId && !"".equals((bankId)))
		{
			params.add(bankId);
			paramTypes.add(0);
			params.add(countryCode);
			paramTypes.add(0);
		}
		else
		{
			params.add(countryCode);
			paramTypes.add(0);
		}	
		
		if(!groupId.equals("ALN"))
		{
			params.add(groupId);
			paramTypes.add(0);
		}
		
		if(!("IFR".equals(groupId) || "RRR".equals(groupId)))
		{
			if(state != null && !state.equals(""))
			{
				params.add(state);
				paramTypes.add(0);
			}
			
			if(city != null && !city.equals(""))
			{
				params.add(city);
				paramTypes.add(0);
			}
		}	
		
		if(keyword != null && !keyword.equals(""))
		{
			if(groupId.equals("IFR") || groupId.equals("RRR"))
			{
				params.add("%" + keyword.toUpperCase() + "%");
				paramTypes.add(0);
				params.add("%" + keyword.toUpperCase() + "%");
				paramTypes.add(0);
			}
			else if ("FOL".equalsIgnoreCase(groupId))
			{
				params.add("%" + keyword.toUpperCase() + "%");
				paramTypes.add(0);
			}
			else
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
		}
		
		if(!groupId.equals("ALN") && currencyCode != null && !currencyCode.equals(""))
		{
			params.add(currencyCode);
			paramTypes.add(0);
		}
		if(groupId.equals("ALN") && countryCode.equals("IN"))
		{
			query.append(" and a.ifscCode != ''				");				
		}
		query.append("	order by a.branchName asc			");	

		try
		{
			Logger.log("getBankBranchDetails"+query, "BankBranch.java", "BankBranch", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(String countryCode,String state,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT DISTINCT		"); 
			selectQry.append("  	bankId,			");  
			selectQry.append("  	bankName		");  
			selectQry.append(" FROM					");
			selectQry.append("  	BankBranch		");
			selectQry.append(" WHERE				");
			selectQry.append("  	countryCode = ? ");
			selectQry.append(" AND 	state = ?		");
			
			params.add(countryCode); 
			paramTypes.add(0);
			params.add(state); 
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public ArrayList getCountryStateCityBanks(String groupId, String countryCode,String stateCode,String city)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT	DISTINCT			 ");
		query.append("		a.bankId,				 "); //0 
		query.append("		a.bankName				 "); //1
		query.append(" FROM							 "); 
		query.append(" 		BankBranch a, GroupBanks b"); 
		query.append(" WHERE						 "); 
		query.append(" 		a.bankId	= b.bankId	 "); 
		query.append("  AND	b.groupId	= ?			 "); 
		query.append("	AND	a.countryCode=?			 "); 
		query.append("	AND	a.stateCode = ?			 "); 
		query.append("	AND	a.cityCode 	= ?			 "); 

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		params.add(city);
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankNameDetails"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryStateCityBanks", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getCorrespondenceBankId(ArrayList fileData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT									");
		query.append(" 		bankId								");
		query.append(" FROM 									");
		query.append(" 		GroupCorrBankAccDetails				");
		query.append(" WHERE 									");
		query.append(" 		groupId = ? 						");
		query.append(" AND	countryCode = ?						");
		query.append(" AND	currencyCode = ?					");
		query.append(" AND  status='Y'							");

		params.add((String)fileData.get(0));
		paramTypes.add(0);
		params.add((String)fileData.get(1));
		paramTypes.add(0);
		params.add((String)fileData.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrespondenceBankId()", "Bank.java", "Bank", t, Logger.CRITICAL,(String)fileData.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry		        = new StringBuffer();
		ArrayList   selectResult		= new  ArrayList();

		try
		{
			
			selQry.append("	SELECT											");     
			selQry.append("		countryCode,                                ");     
			selQry.append("		sendModeCode,                               ");     
			selQry.append("		groupId,									");     
			selQry.append("		recvCurrencyCode							");     
			selQry.append(" FROM                                            ");     
			selQry.append("		GroupCorrBankAccDetails          			");     
			selQry.append(" WHERE                                           "); 
			selQry.append("		  bankId =  ?                          		");
			selQry.append("	 AND countryCode =  ?                           ");
			selQry.append("	 AND currencyCode =  ?                          ");
			selQry.append("	 AND sendModeCode =  ?                          ");
			selQry.append("	 AND recvCountryCode =  ?                       ");
			selQry.append("	 AND recvCurrencyCode =  ?                      ");
			selQry.append("  AND groupId =  ?	                     		");
			//selQry.append("  AND status =  ?                     			");						
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);		
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			//params.add((String)recordList.get(7));
			//paramTypes.add(0);		
										
			try 
			{
				selectResult = repository.getRepositoryItems(selQry, params, paramTypes,(String)recordList.get(6));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL,(String)recordList.get(6));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in checkGroupCorrespondenceBankAccDetails outer catch", "Bank.java", "Bank",e, Logger.CRITICAL,(String)recordList.get(6));
		}
		return selectResult;
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry		        = new StringBuffer();
		ArrayList   selectResult		= new  ArrayList();

		try
		{
				
			selQry.append("	SELECT											");     
			selQry.append("		countryCode,                                ");     
			selQry.append("		sendModeCode,                               ");     
			selQry.append("		groupId,									");     
			selQry.append("		recvCurrencyCode							");     
			selQry.append(" FROM                                            ");     
			selQry.append("		GroupCorrBankAccDetails          			");     
			selQry.append(" WHERE                                           "); 
			selQry.append("		  bankId =  ?                          		");
			selQry.append("	 AND countryCode =  ?                           ");
			selQry.append("	 AND currencyCode =  ?                          ");
			selQry.append("	 AND sendModeCode =  ?                          ");
			selQry.append("	 AND recvCountryCode =  ?                       ");
			selQry.append("	 AND recvCurrencyCode =  ?                      ");
			selQry.append("	 AND  groupId =  ?                         		");
			selQry.append("	 AND  status =  ?                         		");	
			selQry.append("	 AND labelCode =  ?							    ");
			selQry.append("	 AND captionCode =  ?							");
			selQry.append("	 AND valueCode =  ?								");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);		
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);
				
			try 
			{
				selectResult = repository.getRepositoryItems(selQry, params, paramTypes,(String)recordList.get(6));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL,(String)recordList.get(6));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in checkGroupCorrespondenceBankAccDetails outer catch", "Bank.java", "Bank",e, Logger.CRITICAL,(String)recordList.get(6));
		}
		return selectResult;
	}

	public int addGroupCorrespondenceBankAccDetails(ArrayList recordList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		
		try
		{
			insQry.append(" INSERT INTO GroupCorrBankAccDetails (				");
			insQry.append("			 groupId,									");
			insQry.append("			countryCode,								");
			insQry.append("			currencyCode,								");
			insQry.append("			sendModeCode,								");
			insQry.append("			bankId,										");
			insQry.append("			labelCode,									");
			insQry.append("			captionCode,								");
			insQry.append("			valueCode,									");
			insQry.append("			status,										");
			
			insQry.append("			createdBy,									");
			insQry.append("			createdUlId,								");
			insQry.append("			createdDate,								");
			
			insQry.append("			recvCountryCode,							");
			insQry.append("			recvCurrencyCode )	VALUES	(				");
			insQry.append("		      ?,										");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      " + currentdatetime + ",		");
			insQry.append("		      ?,										");
			insQry.append("		      ?	)										");
			

			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);


			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in addGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL,(String)recordList.get(0));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in addGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", e, Logger.CRITICAL,(String)recordList.get(0));
		}
		return insertResult;

	}
	
	public ArrayList getCorrespondenceBankName(String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT DISTINCT				"); 
			selectQry.append("			a.bankId,			"); 
			selectQry.append("			a.bankName			");
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType ='D'		");
			selectQry.append("	AND     b.isSponserBank='Y' ");
			selectQry.append("	ORDER BY bankName			"); 
		
			params.add(groupId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCorrespondenceBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrespondenceBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails)
	{
		ArrayList result				=	new ArrayList();
		StringBuffer query				=   new StringBuffer();
		ArrayList<Object> params		= 	new ArrayList<Object>();
		ArrayList<Integer> paramTypes	=   new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append("		labelCode,							");
		query.append("		captionCode,						");
		query.append("		valueCode							");
		query.append(" FROM										");
		query.append("		GroupCorrBankAccDetails				");
		query.append(" WHERE									");
		query.append("		groupId = ? 						");
		query.append(" AND	countryCode = ? 					");
		query.append(" AND	currencyCode= ? 					");
		query.append(" AND	sendModeCode= ? 					");
		query.append(" AND	bankId = ?							");
		//query.append(" AND	status = ?							");
		query.append(" AND	recvCountryCode = ?					");
		query.append(" AND	recvCurrencyCode = ?				");

		params.add((String)getCorrespondenceBankDetails.get(0));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(1));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(2));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(3));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(4));
		paramTypes.add(0);
		//params.add((String)getCorrespondenceBankDetails.get(5));
		//paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(6));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(7));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)getCorrespondenceBankDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCorrespondenceBankAccDetails", "Bank.java", "Bank", t, Logger.CRITICAL,(String)getCorrespondenceBankDetails.get(0));
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList)
	{
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		try
		{
			insQry.append("	UPDATE GroupCorrBankAccDetails SET 			 ");
			insQry.append("			labelCode=	?,						 "); //6
			insQry.append("			captionCode=?,						 "); //7
			insQry.append("			valueCode=?,						 "); //8
			insQry.append("			status=?, 	                         "); //9
			
			insQry.append("			updatedBy=?, 	                     ");
			insQry.append("			updatedUlId=?,	                     ");
			insQry.append("			updatedDate= " + currentdatetime + " ");
			
			insQry.append(" WHERE										 "); 
			insQry.append("		  	groupId=	?						 "); //0  
			insQry.append("	AND 	countryCode=	?	 				 "); //1  
			insQry.append("	AND		currencyCode=	?					 "); //2  
			insQry.append("	AND		sendModeCode=	?					 "); //3  
			insQry.append("	AND		bankId = ?							 "); //4
			insQry.append("	AND		status = ?							 "); //5
			insQry.append("	AND		recvCountryCode = ?					 "); //10
			insQry.append("	AND		recvCurrencyCode = ?				 "); //11

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);
			params.add((String)recordList.get(11));
			paramTypes.add(0);

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in modifyGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL,(String)recordList.get(0));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in modifyGroupCorrespondenceBankAccDetails outer catch", "Bank.java", "Bank",e, Logger.CRITICAL,(String)recordList.get(0));
		}

		return insertResult;
	}
	
	public ArrayList checkIfscExists(String ifsc,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT 								");
		query.append("		countryCode,					");
		query.append("		state,							");//1
		query.append("		city,							");//2
		query.append("		bankName,						");//3
		query.append("		district,						");//4
		query.append("		ifscCode,						");//5
		query.append("		micrCode,						");//6
		query.append("		branchName,						");//7
		query.append("		branchAddress,					");//8
		query.append("		contact,						");//9
		query.append("		bankId,							");//10
		query.append("		stateCode,						");//11
		query.append("		cityCode						");//12
		query.append(" FROM									");
		query.append("		BankBranch						");
		query.append(" WHERE								");
		query.append(" 		ifscCode = ?					");//16
		query.append(" ORDER BY								");
		query.append("		countryCode						");//18

		params.add(ifsc);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfscExists", "bank.java", "bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query			= null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(ArrayList fileGenerateInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		
			
		query.append(" 	SELECT						");
		query.append(" 		a.bankId,				");
		query.append(" 		b.bankName,				");
		query.append(" 		a.bankCode, 			");
		query.append(" 		a.accountHolder,		");
		query.append(" 	    a.routingNumber,		");
		query.append(" 	    a.accountNo,			");
		query.append(" 	    a.accountType			");
		query.append(" 	FROM						");
		query.append(" 		GroupBanks a,			");
		query.append(" 		Bank b					");
		query.append(" 	WHERE 						");
		query.append(" 		a.bankId = b.bankId 	");
		query.append(" 	AND a.bankType		= 'C'	");
		query.append(" 	AND a.groupId		= ?		");
		query.append(" 	AND a.countryCode	= ?		");
		query.append(" 	AND a.currencyCode	= ?		");
		query.append(" 	AND a.bankId		= ?		");
		
		params.add((String)fileGenerateInfo.get(0)); //GroupId
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(1)); //Country Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(2)); //Currency Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(6)); //Bank Id
		paramTypes.add(0);

		try
		{
			Logger.log("getBankDetails query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO,(String)fileGenerateInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getBankDetails", "Bank.java", "Bank", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;		
			query 		= null;			
		}
		return result;
	}
	
	public ArrayList getMinMaxAccountNo(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			if("ALN".equals((String)reqData.get(0))){
				
				String bankCode = reqData.size() > 3 ? (String) reqData.get(3) : "";
					
				selectQry.append(" select                 ");
				selectQry.append("   minAccNumberLength,  ");
				selectQry.append("   maxAccNumberLength,  ");
				selectQry.append("   accNotype            ");
				selectQry.append(" from                   ");
				selectQry.append("   Bank                 ");
				selectQry.append(" where                  ");
				if(!"".equals(bankCode)) {
					selectQry.append("   BankId = ? AND   ");
					params.add((String)reqData.get(3)); // Bankcode					
					paramTypes.add(0);
				}
				selectQry.append("   BankName = ?         ");
				selectQry.append("   AND isActive = 'Y'   ");
				
				params.add((String)reqData.get(2)); // 0 - BankName					
				paramTypes.add(0);
			}		
			
			else{	
				
				selectQry.append(" SELECT								"); 
				selectQry.append("  CASE   								"); 
				selectQry.append("  	WHEN a.minAccNumberLength > 0  THEN a.minAccNumberLength   "); // 0 
				selectQry.append("  	ELSE b.minAccNumberLength 		"); 
				selectQry.append("  END as minAccLength,	    		"); // 0 
				selectQry.append("  CASE  								"); 
				selectQry.append("  	WHEN a.maxAccNumberLength > 0  THEN a.maxAccNumberLength	"); // 4 
				selectQry.append("  	ELSE b.maxAccNumberLength	   	"); 
				selectQry.append("  END as maxAccLength,	   			"); // 1
				selectQry.append("  CASE   								"); 
				selectQry.append("  	WHEN a.accNoType is not null   THEN a.accNoType	"); 
				selectQry.append("  	ELSE b.accNoType	   			"); 
				selectQry.append("  END as accNoType	   				"); // 2
				selectQry.append(" FROM									");
				selectQry.append("  	GroupBanks a ,	   	    		");
				selectQry.append("  	Bank b	    					");
				selectQry.append(" WHERE								");
				selectQry.append("  	a.bankId =  b.bankId			");
				selectQry.append(" AND  a.groupId 		= ?				");		
				selectQry.append(" AND 	a.countryCode 	= ?   			");
				selectQry.append(" AND	b.bankName		= ?				");
				
				params.add((String)reqData.get(0)); // 0  groupId
				paramTypes.add(0);
				params.add((String)reqData.get(1)); // 1  ,countryCode
				paramTypes.add(0);
				params.add((String)reqData.get(2)); // 2  ,bankId					
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getMinMaxAccountNo", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMinMaxAccountNo", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}	
	
	public ArrayList getCountryStateCityBankBranch(String groupId, String countryCode,String stateCode,String city)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT	DISTINCT			 ");
		query.append("		a.bankId,				 "); //0 
		query.append("		a.bankName				 "); //1
		query.append(" FROM							 "); 
		query.append(" 		BankBranch a, Bank b	"); 
		query.append(" WHERE						 "); 
		query.append(" 		a.bankId	= b.bankId	 ");  
		query.append("	AND	a.countryCode=?			 "); 
		query.append("	AND	a.stateCode = ?			 "); 
		query.append("	AND	a.cityCode 	= ?			 "); 

		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		params.add(city);
		paramTypes.add(0);

		try
		{
			Logger.log("getCountryStateCityBankBranch"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryStateCityBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int checkIfIFSCExists(String countryCode,String ifscCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT ifscCode  FROM BankBranch WHERE ifscCode = ? AND countryCode = ? ");
		
		params.add(ifscCode);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCityExists : "+selectRecordQry.toString(), "City.java", "City", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfIFSCExists", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			recordData = null;
		}

		if(recordData != null && recordData.size() > 0)
		{	
			result = -9;
		}

		return result;
	}

	public ArrayList<String[]> getBankName(String groupId, String countryCode, String keyword, String bankType) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT  DISTINCT			"); //0
			selectQry.append("			a.bankId ,			"); //1
			selectQry.append("			a.bankName,			"); //2
			selectQry.append("			b.isSameBank,		"); //3
			
			if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId.toUpperCase()))) {
				selectQry.append(
					"CASE " +
			        "  WHEN COALESCE(NULLIF(b.minAccNumberLength::text, ''), '0')::INTEGER > 0 " +
			        "  THEN COALESCE(NULLIF(b.minAccNumberLength::text, ''), '0')::INTEGER " +
			        "  ELSE COALESCE(NULLIF(a.minAccNumberLength::text, ''), '0')::INTEGER " +
			        "END AS minAccLength, "
	            ); //4

				selectQry.append(
					"CASE " +
			        "  WHEN COALESCE(NULLIF(b.maxAccNumberLength::text, ''), '0')::INTEGER > 0 " +
			        "  THEN COALESCE(NULLIF(b.maxAccNumberLength::text, ''), '0')::INTEGER " +
			        "  ELSE COALESCE(NULLIF(a.maxAccNumberLength::text, ''), '0')::INTEGER " +
			        "END AS maxAccLength, "
	            ); //5
			}
			else
			{
				selectQry.append("  CASE   								"); 
				selectQry.append("  	WHEN b.minAccNumberLength > 0  THEN b.minAccNumberLength   "); 
				selectQry.append("  	ELSE a.minAccNumberLength 		"); 
				selectQry.append("  END as minAccLength,	    		"); // 4
				selectQry.append("  CASE  								"); 
				selectQry.append("  	WHEN b.maxAccNumberLength > 0  THEN b.maxAccNumberLength	"); 
				selectQry.append("  	ELSE a.maxAccNumberLength	   	"); 
				selectQry.append("  END as maxAccLength,	   			"); // 5
			}
			selectQry.append("  CASE   								"); 
			selectQry.append("  	WHEN b.accNoType is not null   THEN b.accNoType	"); 
			selectQry.append("  	ELSE a.accNoType	   			"); 
			selectQry.append("  END as accNoType	   				"); // 6
			selectQry.append("  ,b.uniqueFieldId1	   				"); // 7
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND		a.isActive = 'Y'	");
			selectQry.append("	AND		b.CountryCode = ?	");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType =?		");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(countryCode);
			paramTypes.add(0);
			params.add(bankType);
			paramTypes.add(0);
			
			if(!"".equals(keyword))
			{
				selectQry.append(" AND  a.bankName LIKE ?	");
		
				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	ORDER BY a.bankName			"); 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList<String[]> getBankFromBankBankBranch(String groupId, String countryCode, String keyword, String bankType) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT  DISTINCT			 "); //0
			selectQry.append("			a.bankId ,			 "); //1
			selectQry.append("			a.bankName,			 "); //2
			selectQry.append("			'',		 			 "); //3
			selectQry.append("  		a.minAccNumberLength,"); // 4
			selectQry.append("  		a.maxAccNumberLength,"); // 5
			selectQry.append(" 	 		a.accNoType	   		 "); // 6
			selectQry.append("	FROM						 "); 
			selectQry.append("			Bank a				 "); 
			
			if(countryCode != null && !countryCode.equals(""))
				selectQry.append("			,bankBranch b		 "); 
			
			selectQry.append("	WHERE	a.isActive = 'Y'					 "); 
			
			if(countryCode != null && !countryCode.equals(""))
			{
				selectQry.append("	AND		a.bankId = b.bankId	 "); 
				//selectQry.append("	AND		b.groupId = ?		");
				selectQry.append("	AND 	b.isActive ='Y'		 ");
				selectQry.append("	AND		b.CountryCode = ?	 ");
			}
			
			//params.add(groupId);
			//paramTypes.add(0);
			
			if(countryCode != null && !countryCode.equals(""))
			{
				params.add(countryCode);
				paramTypes.add(0);
			}
			
			if(!"".equals(keyword))
			{
				selectQry.append(" AND  a.bankName LIKE ?	");
		
				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	ORDER BY a.bankName			"); 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankFromBankBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankFromBankBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	
	public ArrayList<String[]> getProcPartnerBankList(String groupId, String countryCode, String keyword, String bankType, String procPartner) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		 
		try
		{
			selectQry.append("	SELECT  					");//0 
			selectQry.append("			a.bankId ,			"); //1
			selectQry.append("			a.bankName,			"); //2
			selectQry.append("			b.isSameBank,		"); //3
			selectQry.append("  CASE   								"); 
			selectQry.append("  	WHEN b.minAccNumberLength > 0  THEN b.minAccNumberLength   "); 
			selectQry.append("  	ELSE a.minAccNumberLength 		"); 
			selectQry.append("  END as minAccLength,	    		"); // 4 
			selectQry.append("  CASE  								"); 
			selectQry.append("  	WHEN b.maxAccNumberLength > 0  THEN b.maxAccNumberLength	"); // 6 
			selectQry.append("  	ELSE a.maxAccNumberLength	   	"); 
			selectQry.append("  END as maxAccLength,	   			"); // 5
			selectQry.append("  CASE   								"); 
			selectQry.append("  	WHEN b.accNoType is not null   THEN b.accNoType	"); 
			selectQry.append("  	ELSE a.accNoType	   			"); 
			selectQry.append("  END as accNoType	   				"); // 6
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		a.bankId+'~'+b.countryCode in (Select c.bankId+'~'+c.countryCode from BankBranch c where a.bankId=c.bankId and b.countryCode=c.countryCode "); 
			
			if("TERRAPAY".equalsIgnoreCase(procPartner))
			{
				selectQry.append("	and (c.bankName1 <> '' or c.bankName1 <> null))		");
			}
			else if("MONEYGRAM".equalsIgnoreCase(procPartner))
			{
				selectQry.append("	and  (c.ifscCode2 <> '' or c.ifscCode2 <> null))	");
			}
			else if("HBL".equalsIgnoreCase(procPartner))
			{
				selectQry.append("	and  (c.ifscCode3 <> '' or c.ifscCode3 <> null))	");
			}
			else if("USIMONEY".equalsIgnoreCase(procPartner))
			{
				selectQry.append("	and  (c.bankName4 <> '' or c.bankName4 <> null))	");
			}
			else if("IME".equalsIgnoreCase(procPartner))
			{
				selectQry.append("	and  (c.bankName5 <> '' or c.bankName5 <> null))	");
			}
			else if("ARP".equalsIgnoreCase(procPartner))
			{
				selectQry.append("	and  (c.bankName6 <> '' or c.bankName6 <> null))	");
			}
			else
			{
				selectQry.append("	and  (c.bankCode1 <> '' or c.bankCode1 <> null))	");
			} 
		
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND		b.countryCode = ?	");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType =?		");
			
			
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(countryCode);
			paramTypes.add(0);
			params.add(bankType);
			paramTypes.add(0);
			
			if(!"".equals(keyword))
			{
				selectQry.append(" AND  a.bankName LIKE ?	");
		
				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	ORDER BY a.bankName			"); 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTerrapayBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTerrapayBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList<String[]> getProcPartnerMapBankList(String groupId, String countryCode, String keyword, String bankType, String procPartner) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		 
		try
		{
			selectQry.append("	SELECT  					");//0 
			selectQry.append("			a.bankId ,			"); //1
			selectQry.append("			a.bankName,			"); //2
			selectQry.append("			b.isSameBank,		"); //3
			selectQry.append("  CASE   								"); 
			selectQry.append("  	WHEN b.minAccNumberLength > 0  THEN b.minAccNumberLength   "); 
			selectQry.append("  	ELSE a.minAccNumberLength 		"); 
			selectQry.append("  END as minAccLength,	    		"); // 4 
			selectQry.append("  CASE  								"); 
			selectQry.append("  	WHEN b.maxAccNumberLength > 0  THEN b.maxAccNumberLength	"); // 6 
			selectQry.append("  	ELSE a.maxAccNumberLength	   	"); 
			selectQry.append("  END as maxAccLength,	   			"); // 5
			selectQry.append("  CASE   								"); 
			selectQry.append("  	WHEN b.accNoType is not null   THEN b.accNoType	"); 
			selectQry.append("  	ELSE a.accNoType	   			"); 
			selectQry.append("  END as accNoType	   				"); // 6
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		a.bankId+'~'+b.countryCode in (Select c.bankId+'~'+c.countryCode from BankBranch c, BankBranchProcPartnerMap d  where a.bankId=c.bankId and b.countryCode=c.countryCode and c.ifscCode=d.bankBranchCode and c.countryCode=d.recvCountryCode and  d.processingPartner= ?  and d.isActive='Y' and c.bankId=d.bankid )"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND		b.countryCode = ?	");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType =?		");
			
			params.add(procPartner);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(countryCode);
			paramTypes.add(0);
			params.add(bankType);
			paramTypes.add(0);
			
			if(!"".equals(keyword))
			{
				selectQry.append(" AND  a.bankName LIKE ?	");
		
				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	ORDER BY a.bankName			"); 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getProcPartnerMapBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getProcPartnerMapBankList", "Bank.java", "Bank", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getProcPartnerBankBranchDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  procBankCode,						"); 
			selectQry.append("  procBankName,						"); 
			selectQry.append("  procBranchName,						");
			selectQry.append("  procBranchCode						");
			selectQry.append(" FROM									");
			selectQry.append("  	BankBranchProcPartnerMap	  	");
			selectQry.append(" WHERE								");
			selectQry.append("  	recvCountryCode		= ?			");
			selectQry.append(" AND  bankBranchCode 		= ?			");	
			selectQry.append(" AND  bankname	 		= ?			");	
			selectQry.append(" AND 	processingPartner 	= ?   		");
			selectQry.append(" AND  isActive		= 'Y'			");
			
			params.add((String)reqData.get(1)); // 1  recvcountryCode
			paramTypes.add(0);
			params.add((String)reqData.get(2)); // 2  ,ifsscode
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,proc partner					
			paramTypes.add(0);
			params.add((String)reqData.get(4)); // 3 ,proc partner					
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getProcPartnerBankBranchDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProcPartnerBankBranchDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public ArrayList getTerrapayBankDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  a.bankname1,						"); 
			selectQry.append("  a.ifscCode1,						"); 
			selectQry.append("  a.branchIdentifierCode,				");
			selectQry.append("  a.branchName						");
			selectQry.append(" FROM									");
			selectQry.append("  	BankBranch a ,	   	    		");
			selectQry.append("  	GroupBanks b	    			");
			selectQry.append(" WHERE								");
			selectQry.append("  	a.bankId =  b.bankId			");
			selectQry.append(" AND  b.groupId 		= ?				");		
			selectQry.append(" AND 	a.countryCode 	= ?   			");
			selectQry.append(" AND	a.bankName	LIKE  ?				");
			selectQry.append(" AND	a.ifscCode		= ?				");
			
			

			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add("%"+(String)reqData.get(2)+"%"); // 2  ,bankId					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,ifsc					
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTerrapayBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTerrapayBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getMoneygramBankDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  a.bankname2,						"); 
			selectQry.append("  a.ifscCode2,						"); 
			selectQry.append("  a.branchName,						");
			selectQry.append("  a.bankName5,						"); 
			selectQry.append("  a.ifscCode5,						"); 
			selectQry.append("  a.bankName6,						"); 
			selectQry.append("  a.ifscCode6						    "); 
			selectQry.append(" FROM									");
			selectQry.append("  	BankBranch a ,	   	    		");
			selectQry.append("  	GroupBanks b	    			");
			selectQry.append(" WHERE								");
			selectQry.append("  	a.bankId =  b.bankId			");
			selectQry.append(" AND  b.groupId 		= ?				");		
			selectQry.append(" AND 	a.countryCode 	= ?   			");
			selectQry.append(" AND	a.bankName	LIKE  ?				");
			selectQry.append(" AND	a.ifscCode		= ?				");
			
			

			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add("%"+(String)reqData.get(2)+"%"); // 2  ,bankId					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,ifsc					
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTerrapayBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTerrapayBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getUsiMoneyBankDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  a.bankname4,						"); 
			selectQry.append("  a.ifscCode4,						"); 
			selectQry.append("  a.branchName4						");
			selectQry.append(" FROM									");
			selectQry.append("  	BankBranch a ,	   	    		");
			selectQry.append("  	GroupBanks b	    			");
			selectQry.append(" WHERE								");
			selectQry.append("  	a.bankId =  b.bankId			");
			selectQry.append(" AND  b.groupId 		= ?				");		
			selectQry.append(" AND 	a.countryCode 	= ?   			");
			selectQry.append(" AND	a.bankName	LIKE  ?				");
			selectQry.append(" AND	a.ifscCode		= ?				");
			
			

			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add("%"+(String)reqData.get(2)+"%"); // 2  ,bankId					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,ifsc					
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getUsiMoneyBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUsiMoneyBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}

	public ArrayList getTransfastBankDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  a.bankname,						"); 
			selectQry.append("  a.bankCode1,						"); 
			selectQry.append("  a.branchName						");
			selectQry.append(" FROM									");
			selectQry.append("  	BankBranch a ,	   	    		");
			selectQry.append("  	GroupBanks b	    			");
			selectQry.append(" WHERE								");
			selectQry.append("  	a.bankId =  b.bankId			");
			selectQry.append(" AND  b.groupId 		= ?				");		
			selectQry.append(" AND 	a.countryCode 	= ?   			");
			selectQry.append(" AND	a.bankName	LIKE  ?				");
			selectQry.append(" AND	a.ifscCode		= ?				");
			
			

			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add("%"+(String)reqData.get(2)+"%"); // 2  ,bankName					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,ifsc					
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTerrapayBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTerrapayBankDtls", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getHblBankDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  a.bankname3,						"); 
			selectQry.append("  a.ifscCode3							"); 
			selectQry.append(" FROM									");
			selectQry.append("  	BankBranch a ,	   	    		");
			selectQry.append("  	GroupBanks b	    			");
			selectQry.append(" WHERE								");
			selectQry.append("  	a.bankId =  b.bankId			");
			selectQry.append(" AND  b.groupId 		= ?				");		
			selectQry.append(" AND 	a.countryCode 	= ?   			");
			selectQry.append(" AND	a.bankName	LIKE  ?				");
			selectQry.append(" AND	a.ifscCode		= ?				");
			
			

			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add("%"+(String)reqData.get(2)+"%"); // 2  ,bankId					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,ifsc					
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getHblBankDtls", "Bank.java", "HblBankDtls", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHblBankDtls", "Bank.java", "HblBankDtls", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getReceiveFlowBankMapDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT								"); 
			selectQry.append("  bankName,							"); 
			selectQry.append("  bankId								"); 
			selectQry.append(" FROM									");
			selectQry.append("  	transfastReceiveFlowBankMap		");
			selectQry.append(" WHERE								");
			selectQry.append(" 		groupId 		= ?				");		
			selectQry.append(" AND 	recvCountryCode = ?   			");
			selectQry.append(" AND	recvCurrencyCode= ?				");
			selectQry.append(" AND	mcBankName		= ?				");
			selectQry.append(" AND	isActive		= 'Y'			");
			
			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add((String)reqData.get(2)); // 1  ,countryCode
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 1  ,countryCode
			paramTypes.add(0);
			
			if (null !=(String)reqData.get(4)  && !"".equalsIgnoreCase((String)reqData.get(4)))
			{
				selectQry.append(" AND	txnType		= ?			");
				params.add((String)reqData.get(4)); // 1  ,countryCode
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReceiveFlowBankMapDtls", "Bank.java", "getReceiveFlowBankMapDtls", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiveFlowBankMapDtls", "Bank.java", "getReceiveFlowBankMapDtls", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}

	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp, String countryCode)
	{
		HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
		ArrayList result                    = new ArrayList();
		ArrayList<Object> params            = new ArrayList<Object>();
		ArrayList<Integer> paramTypes       = new ArrayList<Integer>();
		StringBuffer query                  = new StringBuffer();

		if(ifscCodeMapTemp != null && ifscCodeMapTemp.size() > 0)
		{
			query.append("  SELECT                  ");
			query.append("      a.ifscCode,         ");
			query.append("      b.isSameBank,       ");
			query.append("      a.bankName,         ");
			query.append("      a.branchName,       ");
			query.append("      b.isIMPSReady       ");
			query.append("  FROM                    ");
			query.append("      BankBranch a,       ");
			query.append("      GroupBanks b        ");
			query.append("  WHERE                   ");
			query.append("      b.groupId = ?       ");
			query.append("  AND a.bankId = b.bankId ");

			if(null != countryCode && !"".equals(countryCode))
				query.append("  AND b.countryCode = ?   ");

			params.add(groupId);
			paramTypes.add(0);

			if(null != countryCode && !"".equals(countryCode))
			{
				params.add(countryCode);
				paramTypes.add(0);
			}

			query.append("AND (a.ifscCode IN    ( ");
			for(int count = 0 ; count < ifscCodeMapTemp.size() ; count++)
			{
				if(count == (ifscCodeMapTemp.size()-1))
					query.append("? ))  ");
				else if((count+1) % 999 == 0)
					query.append("? ) OR    a.ifscCode  IN ( ");
				else
					query.append("?, ");

				params.add(ifscCodeMapTemp.get(count));
				paramTypes.add(0);
			}

			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("query " + query + "\n params : " + params + " : Error in getIFSCCodeList", "Bank.java", "Bank", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				query       = null;
				params      = null;
				paramTypes  = null;
			}
		}

		if(result != null && result.size() > 0)
		{
			for(int i=0; i < result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				ifscCodeMap.put((temp[0] == null ? "" : temp[0]), (temp[1] == null ? "" : temp[1]) + "~" + (temp[4] == null ? "" : temp[4]) + "~" + (temp[2] == null ? "" : temp[2]) + "~" + (temp[3] == null ? "" : temp[3]));
			}
		}

		return ifscCodeMap;
	}

}
