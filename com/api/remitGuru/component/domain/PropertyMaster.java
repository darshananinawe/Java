/*
 * @(#)PropertyMaster.java	03-July-2025
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.File;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			PropertyMaster

*  Class Description:	This class use to manage PropertyMaster details.

*  Methods List:         
 
    public int addPropertyDtls(ArrayList propData);
	
	public boolean isPropExists(String groupId, String keys, String value);
   
	 						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addPropertyMaster.jsp

*  Version:				1.00, 03-July-2025

*  Author:				Darshana Ninawe
*/

public class PropertyMaster implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public PropertyMaster(){

		repository = new SQLRepository();
	}
	
	public int addPropertyDtls(ArrayList propData)
	{  
		ArrayList quries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		boolean result = isPropExists((String)propData.get(0), (String)propData.get(1),(String)propData.get(2));

		if (result)
		{
			try
			{
				insQry.append(" INSERT INTO	propertyMaster (	");
				insQry.append("		groupId,			");
				insQry.append("		propertyname,		");
				insQry.append("		propertyvalue,		");
				insQry.append("		isActive,			");
				insQry.append("		createdBy,			");
				insQry.append("		createdDate)		");
				insQry.append("	VALUES (? ,				");
				insQry.append("			? ,				");
				insQry.append("			? ,				");
				insQry.append("			? ,				");
				insQry.append("			? ,				");
				insQry.append("			GETDATE() )		");

				params.add((String)propData.get(0));
				paramTypes.add(0);  
				params.add((String)propData.get(1));
				paramTypes.add(0);
				params.add((String)propData.get(2));
				paramTypes.add(0);
				params.add((String)propData.get(3));
				paramTypes.add(0);
				params.add((String)propData.get(4));
				paramTypes.add(0);

				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)propData.get(0));

					Logger.log("addPropertyDtls insQry : " + insQry + "\n params : " + params, "PropertyMaster.java", "PropertyMaster", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addPropertyDtls", "PropertyMaster.java", "PropertyMaster", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in addPropertyDtls", "PropertyMaster.java", "PropertyMaster", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				insQry      = null;
				params      = null;
				paramTypes  = null;
			}
		}
		else
		{
			insertResult = -9;
		}
		return insertResult;
	}

	public boolean isPropExists(String groupId, String keys, String value)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= true;

		StringBuffer selectRecordQry = new StringBuffer("SELECT propertyvalue FROM propertyMaster WHERE groupId = ? AND propertyname = ? AND propertyvalue = ? AND isActive = 'Y' ");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(keys);
		paramTypes.add(0);
		params.add(value);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());

			if(recordData != null && recordData.size() > 0)
			{
				result = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isPropExists", "PropertyMaster.java", "PropertyMaster", t, Logger.CRITICAL);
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
	
	public int modifyPropertyDtls(ArrayList propData)
	{
		ArrayList quries							 = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList		 = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int updateResult							 = -1;
		int dataArrayStart							 = 0;

		try
		{	
			for(int x=dataArrayStart; x < propData.size(); x = x+6)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  propertyMaster SET	");      
				updQry.append("		propertyvalue	 = ?,	");
				updQry.append("		propertyname	 = ?, 	");
				updQry.append("		isActive = ?, 			");
				updQry.append("		groupId  = ?, 			");
				updQry.append("		updatedBy = '-7', 		");
				updQry.append("		updatedDate = GETDATE() ");
				updQry.append("	WHERE 						");
				updQry.append("		groupId	= ?				");
				updQry.append("	AND	propId 	= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)propData.get(x)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+3)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+1)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+5)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+2)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+4)); 
				paramTypes.add(0);
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("updateProperties query :  "+ updQry.toString() + "\n  params : " + params , "PropertyMaster.java", "PropertyMaster", null, Logger.INFO);
			}
			try 
			{
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)propData.get(2));

				Logger.log(" updateProperties query :  \n  updateResult : "  + updateResult , "PropertyMaster.java", "PropertyMaster", null, Logger.INFO);
				
				if(updateResult > 0)
				{
					writeToFile();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in inner updateProperties", "PropertyMaster.java", "PropertyMaster", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outer updateProperties", "PropertyMaster.java", "PropertyMaster", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}
		return updateResult;
	}

	public void writeToFile()
	{
		try 
		{
			String path = EnvProperties.getValue("PROPERTY_FILE_PATH");
			String fileName = "PropertyUpdate.txt";
			String filePath = path + fileName;

			File file = new File(filePath);
			boolean append = file.exists();
			FileOutputStream fw = new FileOutputStream(file, append);

			fw.write(("Updated_On = " + new java.util.Date()).getBytes());
			fw.flush();
			fw.close();

			Logger.log("Updated properties written to file: " + filePath, "PropertyMaster.java", "PropertyMaster", null, Logger.INFO);
		} 
		catch (Exception e)
		{
			Logger.log("Error writing updated properties to file: " + e.getMessage(), "PropertyMaster.java", "PropertyMaster", e, Logger.CRITICAL);
		}
	}
}
