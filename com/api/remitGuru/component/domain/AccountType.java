package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class AccountType implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public AccountType(){

		repository = new SQLRepository();
	}

	public ArrayList getAccountTypeFromConstCode(String groupId, String constCode,String subConstCode) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		accountType, 			");
		query.append("		constCode				");
		query.append(" FROM							");
		query.append("		AccTypeConstCodeMap 	");
		query.append(" WHERE						");
		query.append("		 constCode = ?			");	
		query.append(" 	AND	isActive = 'Y'			");

		params.add(constCode);
		paramTypes.add(0);	
		
		if(!"".equals(subConstCode) && "IUK".equals(groupId))
		{
			query.append("	AND	subConstCode = ?		");
	
			params.add(subConstCode);
			paramTypes.add(0);
		}	
				
		query.append(" order by createdDate desc	");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getAccountTypeFromConstCode query :"+ query +"params :" + params +"result :" + result.size() , "AccountType.java", "AccountType", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAccountTypeFromConstCode", "AccountType.java", "AccountType", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getBeneStatusCode(String groupId, String statusCode) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		statusCode, 			");
		query.append("		statusCodeDesc			");
		query.append(" FROM							");
		query.append("		beneStatusCode		 	");
		query.append(" WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	statusCode = ?			");
		query.append(" AND	isActive = 'Y'			");
		query.append(" order by createdDate desc	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(statusCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBeneStatusCode() :", "AccountType.java", "AccountType", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
}
