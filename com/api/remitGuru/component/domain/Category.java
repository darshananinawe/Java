/*
 * @(#)Category.java	16-Mar-2012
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
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.CurrentThreadRequest;

/**
*  Class Name:			Category

*  Class Description:	This class use to manage Category details.

*  Methods List: 
    
    public int addCategory(ArrayList categoryInfo);
	
	public int checkCategoryExists(String categoryName);
	
	public ArrayList getCategoriesList();
	
	public ArrayList getActiveCategoriesList();
	
	public ArrayList getCategoryDetails(String categoryId);
	
	public int modifyCategory(ArrayList formData);

	public int checkCategoryExists(String categoryName, String categoryId);

	public int deleteCategory(String categoryId);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addCategoryAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar
*/

public class Category implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;

	 
	/**
	 *	Default no parameter constructor
	 */

	public Category()
	{
		repository = new SQLRepository();
	}

	/**
	 * This method provides functionality to insert the table Category_mst
	 * 
	 */
	public int addCategory(ArrayList categoryInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)categoryInfo.get(3));
		
		try
		{
			int result = checkCategoryExists((String)categoryInfo.get(0),(String)categoryInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO category_mst (	");
				insQry.append("		categoryName,			");
				insQry.append("		categoryDesc,			");
				insQry.append("		categoryIcon,			");
				insQry.append("		isActive, 				");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,			");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, 'Y',?, ?," + currentdatetime + " ) ");

				params.add((String)categoryInfo.get(0));
				paramTypes.add(0);
				params.add((String)categoryInfo.get(1));
				paramTypes.add(0);
				params.add((String)categoryInfo.get(2));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addCategory : "+insQry.toString(), "Category.java", "Category", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)categoryInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCategory", "Category.java", "Category", t, Logger.CRITICAL,(String)categoryInfo.get(3));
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
			Logger.log("Error in addCategory", "Category.java", "Category", t, Logger.CRITICAL,(String)categoryInfo.get(3));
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

	public int checkCategoryExists(String categoryName,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT categoryName FROM category_mst WHERE upper(categoryName) = upper( ? )");

		params.add(categoryName);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCategoryExists : "+selectRecordQry.toString(), "Category.java", "Category", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCategoryExists", "Category.java", "Category", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList getCategoriesList(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();

		query.append(" SELECT					");
		query.append("		categoryId,			");
		query.append("		categoryName,		");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		category_mst	 	");
		query.append(" ORDER BY					");
		query.append("		categoryName		");

		try
		{
			//Logger.log("getActiveCategoriesList"+query, "Category.java", "Category", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCategoriesList", "Category.java", "Category", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getActiveCategoriesList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result   = new ArrayList();

		query.append(" SELECT					");
		query.append("		categoryId,			");
		query.append("		categoryName		");
		query.append(" FROM						");
		query.append("		category_mst	 	");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		categoryName		");

		try
		{
			//Logger.log("getActiveCategoriesList"+query, "Category.java", "Category", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCategoriesList", "Category.java", "Category", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	/**
	This method provides the functionality  to get the CategorylistDetails
	*/
	public ArrayList getCategoryDetails(String categoryId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result	 			= new ArrayList();

		query.append(" SELECT                    ");
		query.append("		categoryName,		 ");
		query.append("		categoryDesc,	     ");
		query.append("		categoryIcon,		 ");
		query.append("		isActive			 ");
		query.append(" FROM						 ");
		query.append("		category_mst		 ");
		query.append(" WHERE					 ");
		query.append("		categoryId = ?       ");

		params.add(categoryId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCategoryDetails"+query, "Category.java", "Category", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCategoryDetails", "Category.java", "Category", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;	
			query 		= null;
		}

		return result;
	}
	/*
	This method provides the functionality  to modify the CategorylistDetails
	 */

	public int modifyCategory(ArrayList formData)
	{      
        ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(5));
		
		try
		{
			int result = checkCategoryExists((String)formData.get(0),(String)formData.get(4), (String)formData.get(5));

			if (result != -9)
			{
				updQry.append(" UPDATE	category_mst  SET			");
				updQry.append("		categoryName		= ? ,       ");
				updQry.append("		categoryDesc		= ? ,       ");
				updQry.append("		categoryIcon		= ? ,       ");
				updQry.append("		isActive			= ? ,       ");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedUlId			= ?,		");
				updQry.append("		updatedDate	= "+currentdatetime+" ");
				updQry.append(" WHERE	categoryId		= ?         ");

				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)formData.get(4));
				paramTypes.add(0);
				
				//Logger.log("modifyCategory: "+updQry.toString(), "Category.java", "Category", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(5));			
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCategory", "Category.java", "Category", t, Logger.CRITICAL,(String)formData.get(5));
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

	public int checkCategoryExists(String categoryName, String categoryId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT categoryName FROM category_mst WHERE upper(categoryName) = upper( ? ) and categoryId <> ? ");

		params.add(categoryName);
		paramTypes.add(0);
		params.add(categoryId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCategoryExists : "+selectRecordQry.toString(), "Category.java", "Category", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCategoryExists", "Category.java", "Category", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;	
			selectRecordQry = null;
			recordData 		= null;
		}
		
		return result;
	}

	/**
	this method provides the functionality to delete the category
	 **/
	public int deleteCategory(String categoryId,String groupId)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer(1000);
		int updateResult 				= -1;

		try
		{	   
			updQry.append(" UPDATE	category_mst SET	");
			updQry.append("			isActive	= 'N'	");
			updQry.append(" WHERE	categoryId	=  ?	");

			params.add(categoryId);
			paramTypes.add(0);

			//Logger.log("deleteCategory : "+updQry.toString(), "Category.java", "Category", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteCategory", "Category.java", "Category", t, Logger.CRITICAL,groupId);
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
	
}
