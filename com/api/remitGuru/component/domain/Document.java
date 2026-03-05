/*
 * @(#)Document.java	04-May-2012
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
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			Document

*  Class Description:	This class use to manage Document details.

*  Methods List:         

	public int addDocumentMaster(ArrayList DocData);
	
	public int checkDocExists(String docType , String docName, String groupId);
	
	public ArrayList getDocList(String groupId);
	
	public ArrayList getDocDetails(String docId, String groupId);
	
	public int modifyDoc(ArrayList docData);
	
	public int checkDocExists(String docId , String docType, String groupId);
	
	public int addGroupCountryDocuments(ArrayList docInfo);
	
	public int checkIfDocExists(ArrayList docData);
	
	public int modifyGroupCountryDoc(ArrayList docData);
	
	*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addDocumentMaster.jsp

*  Version:				1.00, 04-May-2012

*  Author:				Shankar
*/	
public class Document implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public Document(){

		repository = new SQLRepository();
	}
	
	public int addDocumentMaster(ArrayList DocData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)DocData.get(8));
		try
		{
			int result = checkDocExists((String)DocData.get(0),(String)DocData.get(1), (String)DocData.get(8));

			if (result != -9)
			{
				insQry.append(" INSERT INTO DocumentMaster (	");
				insQry.append("		docType,					");
				insQry.append("		docName,					");
				insQry.append("		docDesc,					");
				insQry.append("		idProof,					");
				insQry.append("		addressProof,				");
				insQry.append("		txnProof,					");
				insQry.append("		isExpiryFlag,				");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ?, ?, ?, ?, ?, ?,?, " + currentdatetime +" )	");

				params.add((String)DocData.get(0));
				paramTypes.add(0);
				params.add((String)DocData.get(1));
				paramTypes.add(0);
				params.add((String)DocData.get(2));
				paramTypes.add(0);
				params.add((String)DocData.get(3));
				paramTypes.add(0);	
				params.add((String)DocData.get(4));
				paramTypes.add(0);				
				params.add((String)DocData.get(5));
				paramTypes.add(0);
				params.add((String)DocData.get(6));
				paramTypes.add(0);
				params.add((String)DocData.get(7));
				paramTypes.add(0);
				params.add((String)DocData.get(9));
				paramTypes.add(0);

				try 
				{

					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)DocData.get(8));

					Logger.log("addDocumentMaster : "+ insQry.toString() + "\n params :" + params, "Document.java", "Document", null, Logger.INFO,(String)DocData.get(8));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addDocumentMaster", "Document.java", "Document", t, Logger.CRITICAL, (String)DocData.get(8));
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
			Logger.log("Error in addDocumentMaster", "Document.java", "Document", t, Logger.CRITICAL, (String)DocData.get(8));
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
	
	public int checkDocExists(String docType , String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT docName FROM DocumentMaster WHERE docType = ?");

		params.add(docType);
		paramTypes.add(0);

		try
		{

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
		
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}

			Logger.log("checkDocExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "Document.java", "Document", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDocExists", "Document.java", "Document", t, Logger.CRITICAL,groupId);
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
	
	public int getUpdateUserDocList(ArrayList updateDocReqParam)
	{
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int updateResult 				= -1;
		boolean dateStatus = false;
		
		if("SEND".equals((String)updateDocReqParam.get(2)))
		{
			
			updQry.append(" UPDATE	SenderRiskDocUploadDetails  SET	");
		 			
			if(null != (String)updateDocReqParam.get(5) && !"".equals((String)updateDocReqParam.get(5)))
			{
				updQry.append("		isActive = ?,		");
 			}			
 			
			updQry.append("		orderid = ?				");
			updQry.append(" WHERE						");
			updQry.append("		groupId	= ?				");
			updQry.append(" AND	userId 	= ?				");
			updQry.append(" AND	srduId 	= ?				");
			
			if(null != (String)updateDocReqParam.get(5) && !"".equals((String)updateDocReqParam.get(5)))
			{
				params.add((String)updateDocReqParam.get(5));
				paramTypes.add(0);
			}
			
			params.add((String)updateDocReqParam.get(6));
			paramTypes.add(0);
			
			params.add((String)updateDocReqParam.get(0));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(1));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(4));
			paramTypes.add(0);
		}
		else if("RECV".equals((String)updateDocReqParam.get(2)))
		{
			updQry.append(" UPDATE	ReceiverRiskDocUploadDetails  SET	");
 			 
			if(null != (String)updateDocReqParam.get(5) && !"".equals((String)updateDocReqParam.get(5)))
			{
				updQry.append("		isActive = ?,		");
 			}			
			
			updQry.append("		orderid = ?				");			
			updQry.append(" WHERE						");
			updQry.append("		groupId	= ?				");
			updQry.append(" AND	sendUserId 	= ?			");
			updQry.append(" AND	rrduId 	= ?				");
			updQry.append(" AND	recvnickname 	= ?		");
			

			if(null != (String)updateDocReqParam.get(5) && !"".equals((String)updateDocReqParam.get(5)))
			{
				params.add((String)updateDocReqParam.get(5));
				paramTypes.add(0);			
			}
			
			params.add((String)updateDocReqParam.get(6));
			paramTypes.add(0);			
			params.add((String)updateDocReqParam.get(0));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(1));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(4));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(3));
			paramTypes.add(0);
		}		
		else if("Corp".equals((String)updateDocReqParam.get(2)))
		{
			updQry.append(" UPDATE	SenderRiskDocUploadDetails  SET	");
 			
			 
			updQry.append("		isActive = ?			");			
 			updQry.append(" WHERE						");
			updQry.append("		groupId	= ?				");
			updQry.append(" AND	userId 	= ?				");
			updQry.append(" AND	srduId 	= ?				");
			
			 
			params.add((String)updateDocReqParam.get(5));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(0));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(1));
			paramTypes.add(0);
			params.add((String)updateDocReqParam.get(4));
			paramTypes.add(0);
		}

		try
		{
			if("SEND".equals((String)updateDocReqParam.get(2)))
			{
				dateStatus = checkDocExpiryDate(updateDocReqParam);
				if(dateStatus)
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updateDocReqParam.get(0));					
				}else {
					return 4881;					
				}
									
			}else {
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updateDocReqParam.get(0));
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUpdateUserDocList :", "Document.java", "Document", t, Logger.CRITICAL);
		}
		finally
		{
			updQry = null;
		}
		
		return updateResult;
	}
	
	public boolean checkDocExpiryDate(ArrayList updateDocReqParam)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		String groupId = (String)updateDocReqParam.get(0);
		String DateStatus = "Expired";
		
		query.append(" SELECT												");
		query.append("		CASE											");
		query.append("		WHEN EXPIRYDATE < GETDATE() THEN 'Expired'		");
		query.append("		ELSE 'Not Expired'								");
		query.append("		END AS 'DateStatus'								");
		query.append(" FROM													");
		query.append("		SenderRiskDocUploadDetails	 					");
		query.append(" WHERE 	 groupId = ?								");
		query.append(" AND   	 userId = ?									");
		query.append(" AND   	 srduId = ?									");
	
		params.add(groupId);
		paramTypes.add(0);
		params.add((String)updateDocReqParam.get(1));
		paramTypes.add(0);
		params.add((String)updateDocReqParam.get(4));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("\n 331 query :"+query +"params "+params , "Document.java", "Document", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDocExpiryDate", "Document.java", "Document", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;			
		}
		
		try {
				if(null != result && result.size() > 0)
				{
					String [] temp		= (String [])result.get(0);
			
					DateStatus = temp[0] == null ? "" :temp[0];
				}
			}
			catch(Throwable t)
			{
					Logger.log("Error in checkDocExpiryDate els", "Document.java", "Document", t, Logger.CRITICAL,groupId);
			}
		
		if("Not Expired".equalsIgnoreCase(DateStatus))
			return true;			
		else 
			return false;		
	}
	
	public ArrayList getDocCountryMapList(String groupId, String idFor, String countyCode, String txnProof)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.docId,					");//0
		query.append("		b.docType,					");//1
		query.append("		b.docName,					");//2
		query.append("		a.documentDisplayName,		");//3
		query.append("		a.isExpiryFlag,				");//4
		query.append("		a.idProof,					");//5
		query.append("		a.addressProof,				");//6
		query.append("		a.txnProof					");//7
		query.append(" FROM								");
		query.append("		GroupCountryDocuments a,	");
		query.append("		DocumentMaster b			");
		query.append(" WHERE							");
		query.append("		a.docId 	= b.docId		");
		query.append(" AND	a.groupId 	= ?				");
		query.append(" AND	a.isActive 	= 'Y'			");
		query.append(" AND	b.isActive 	= 'Y'			");
		query.append(" AND 	b.idFor 	 = ?			");
		
		if(null != countyCode && !"".equals(countyCode)){
			query.append("AND	a.countryCode = ?		");
		}
		if(null != txnProof && !"".equals(txnProof)){
			query.append("AND	b.txnProof = ?		");
		}
		
		query.append(" ORDER BY							");
		query.append("		a.documentDisplayName		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(idFor);
		paramTypes.add(0);
		
		if(null != countyCode && !"".equals(countyCode)){
			params.add(countyCode);
			paramTypes.add(0);
		}
		
		if(null != txnProof && !"".equals(txnProof)){
			
			params.add(txnProof);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocCountryMapList :", "Document.java", "Document", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public ArrayList getDocList(String groupId,String idFor)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT					");
		query.append("		docId,				");
		query.append("		docType,			");
		query.append("		docName				");
		query.append(" FROM						");
		query.append("		DocumentMaster	 	");
		query.append(" WHERE 	isActive = 'Y'	");
		query.append(" AND 	  	idFor 	 = ?	");
		query.append(" ORDER BY					");
		query.append("		docName				");

		params.add(idFor);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("query :"+query +"params "+params , "Document.java", "Document", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocList", "Document.java", "Document", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;			
		}

		return result;
	}

	public ArrayList getDocDetails(String docId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT                       ");
		query.append("		docId,			    	");
		query.append("		docType,			    ");
		query.append("		docName,			    ");
		query.append("		docDesc,			    ");
		query.append("		idProof,				");
		query.append("		addressProof,			");
		query.append("		txnProof,				");
		query.append("		isExpiryFlag,			");
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		DocumentMaster			");
		query.append(" WHERE					    ");
		query.append("		docId = ?				");

		params.add(docId);
		paramTypes.add(0);

		try
		{

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("query : "+ query + "\n params : " + params, "Document.java", "Document", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocDetails ", "Document.java", "Document", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}
	
	public int checkDocExists(String docId , String docType, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT docType FROM DocumentMaster WHERE upper(docType) = upper( ? ) and docId <> ?");

		params.add(docType);
		paramTypes.add(0);
		params.add(docId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}
			
			Logger.log("checkDocExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "Document.java", "Document", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDocExists", "Document.java", "Document", t, Logger.CRITICAL,groupId);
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

	public int modifyDoc(ArrayList docData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)docData.get(9));
		try
		{
			int result = checkDocExists((String)docData.get(0), (String)docData.get(1),(String)docData.get(8));

			if (result != -9)
			{
				updQry.append(" UPDATE	DocumentMaster  SET	");
				updQry.append("		docType		= ? ,		");
				updQry.append("		docName		= ? ,		");
				updQry.append("		docDesc		= ? ,		");
				updQry.append("		idProof		= ?	,		");
				updQry.append("		addressProof	= ?	,	");
				updQry.append("		txnProof	= ?	,		");
				updQry.append("		isExpiryFlag	= ?	,	");
				updQry.append("		isActive	= ?	,		");
				updQry.append("		updatedBy	= ?	,		");
				updQry.append("		updatedDate	= " + currentdatetime +"	");
				updQry.append(" WHERE	docId	= ?			");

				params.add((String)docData.get(1));
				paramTypes.add(0);
				params.add((String)docData.get(2));
				paramTypes.add(0);
				params.add((String)docData.get(3));
				paramTypes.add(0);
				params.add((String)docData.get(4));
				paramTypes.add(0);
				params.add((String)docData.get(5));
				paramTypes.add(0);
				params.add((String)docData.get(6));
				paramTypes.add(0);
				params.add((String)docData.get(7));
				paramTypes.add(0);
				params.add((String)docData.get(8));
				paramTypes.add(0);
				params.add((String)docData.get(10));
				paramTypes.add(0);
				params.add((String)docData.get(0));
				paramTypes.add(0);

				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)docData.get(9));	

				Logger.log("updqry : "+updQry.toString() + "\n params :" +params, "Document.java", "Document", null, Logger.INFO,(String)docData.get(9));
			}
			else
			{
				updateResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyRole", "Document.java", "Document", t, Logger.CRITICAL,(String)docData.get(9));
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
	
	
	public int checkIfDocExists(ArrayList docData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT docId  FROM GroupCountryDocuments WHERE groupId = ? AND countryCode =?  AND docId = ? ");

		params.add((String)docData.get(0));
		paramTypes.add(0);
		params.add((String)docData.get(1));
		paramTypes.add(0);
		params.add((String)docData.get(2));
		paramTypes.add(0);

		try
		{

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)docData.get(0));
		
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}

			Logger.log("checkIfDocExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "Document.java", "Document", null, Logger.INFO, (String)docData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfDocExists", "Document.java", "Document", t, Logger.CRITICAL, (String)docData.get(0));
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
	
public int addGroupCountryDocuments(ArrayList docInfo)
{
	ArrayList<Object> params			= new ArrayList<Object>();
	ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
	ArrayList isExistBlackListedData	= new ArrayList();
	StringBuffer insQry		        	= new StringBuffer();
	int insertResult		            = -1;
	String currentdatetime = SQLRepository.getCurrentDatetime((String)docInfo.get(0));
	
	try
	{
		int result = checkIfDocExists(docInfo);
		
	 if (result != -9)
	 {
		insQry.append(" INSERT INTO GroupCountryDocuments (				");
		insQry.append("		groupId     ,								");//0      
		insQry.append("		countryCode ,								");//1      
		insQry.append("		docId ,										");//2      
		insQry.append("		documentDisplayName ,						");//3      
		insQry.append("		isActive,									");//4  
		insQry.append("		createdBy,									");//5  	 
		insQry.append("		createdDate									");	
		insQry.append("		) VALUES (									");     
		insQry.append("		? , 										");
		insQry.append("		? , 										");
		insQry.append("		? , 										");
		insQry.append("		? , 										");
		insQry.append("		? , 										");
		insQry.append("		? , 										");
		insQry.append("		" + currentdatetime +" ) 			");
		
		params.add((String)docInfo.get(0));
		paramTypes.add(0);
		params.add((String)docInfo.get(1));
		paramTypes.add(0);
		params.add((String)docInfo.get(2));
		paramTypes.add(1);
		params.add((String)docInfo.get(3));
		paramTypes.add(0);
		params.add((String)docInfo.get(4));
		paramTypes.add(0);
		params.add((String)docInfo.get(5));
		paramTypes.add(0);
	  
		try
		{
			insertResult = repository.executeQuery(insQry, params, paramTypes, (String)docInfo.get(0));
			Logger.log(" addGroupCountryDocuments insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "Document.java", "Document", null, Logger.INFO, (String)docInfo.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in addGroupCountryDocuments", "Document.java", "Document", t, Logger.CRITICAL, (String)docInfo.get(0));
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
		Logger.log("Error in addGroupCountryDocuments", "Document.java", "Document", t, Logger.CRITICAL, (String)docInfo.get(0));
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

	public int modifyGroupCountryDoc(ArrayList docData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)docData.get(0));
		
		try
		{
				updQry.append(" UPDATE	GroupCountryDocuments  SET	");
				updQry.append("		documentDisplayName	= ?	,		");
				updQry.append("		isActive		= ?	,			");
				updQry.append("		updatedBy		= ? ,			");
				updQry.append("		updatedDate		= " + currentdatetime +" ");
				updQry.append(" WHERE	groupId		= ?				");
				updQry.append(" AND		countryCode	= ?				");
				updQry.append(" AND		docId		= ?				");

				params.add((String)docData.get(3));
				paramTypes.add(0);
				params.add((String)docData.get(4));
				paramTypes.add(0);
				params.add((String)docData.get(5));
				paramTypes.add(0);
				params.add((String)docData.get(0));
				paramTypes.add(0);
				params.add((String)docData.get(1));
				paramTypes.add(0);
				params.add((String)docData.get(2));
				paramTypes.add(0);

				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)docData.get(0));	

				Logger.log("updqry : "+updQry.toString() + "\n params :" +params + "\n updateResult :" +updateResult, "Document.java", "Document", null, Logger.INFO, (String)docData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryDoc", "Document.java", "Document", t, Logger.CRITICAL, (String)docData.get(0));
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
	
}
