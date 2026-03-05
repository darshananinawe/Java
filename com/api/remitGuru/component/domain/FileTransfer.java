package com.api.remitGuru.component.domain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			FileTransfer

*  Class Description:	This class use to manage File Transfer via FTP

*  Methods List:         
  
  	public ArrayList getFTPServiceProviderData(ArrayList ftpSPData)
	   
	public ArrayList getFTPFileDetails(int ftpFileId,String groupId)
	 
	public int updateFTPFileDetailsStatus(int ftpFileId,String status,String loginId,String groupId)

	public int updateFTPUploadedFilePath(ArrayList ftpFileUpdateData)
	
	public int updateFTPFileDetailsFileName(ArrayList ftpFileUpdateData)
	
	public int updateFTPAckFileDtls(int ftpFileId,String fileName,String loginId,String groupId)
	
	public int insertFTPFileDetails(ArrayList ftpFileDetails)
	
	public ArrayList getFTPFileCount(ArrayList ftpFileData)
	
	public ArrayList getFTPNotDwFiles(ArrayList ftpDetails)
	
	public int modifyFTPServiceProviderData(ArrayList ftpSPData)
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/groupTransferFilesListAction.jsp
											 secure/admin/getFilesFTP.jsp
*  Version:				1.00, 27-August-2013

*  Author:				Avenues
*/

public class FileTransfer implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public FileTransfer(){

		repository = new SQLRepository();
	}
	
	public ArrayList getFTPServiceProviderData(ArrayList ftpSPData)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		query.append(" SELECT										");
		query.append(" 		spId,									");
		query.append(" 		spName,									");
		query.append(" 		spDesc,									");
		query.append(" 		groupId,								");
		query.append(" 		countryCode,							");
		query.append(" 		currencyCode,							");
		query.append(" 		fileEvent,								");
		query.append(" 		fileType,								");
		query.append(" 		ftpHostName,							");
		query.append(" 		ftpPort,								");
		query.append(" 		fileUserName,							");
		query.append(" 		filePassword,							");
		query.append("		ftpDirectory,							");
		query.append(" 		createdDate,							");
		query.append(" 		isActive								");
		query.append(" FROM											");
		query.append(" 		FTPServiceProvider 						");
		query.append(" WHERE										");
		query.append("	   spName = ?								");
		query.append(" AND groupId	= ?								");
		query.append(" AND countryCode = ?							");
		query.append(" AND currencyCode = ?							");
		query.append(" AND fileEvent = ?							");
		query.append(" AND fileType = ?								");
		query.append(" AND isActive = 'Y'							");
				
		params.add((String)ftpSPData.get(4));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(0));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(1));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(2));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(5));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(3));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)ftpSPData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFTPServiceProviderData", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpSPData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getFTPServiceProviderDataAdmin(ArrayList ftpSPData)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		query.append(" SELECT										");
		query.append(" 		spId,									");
		query.append(" 		spName,									");
		query.append(" 		spDesc,									");
		query.append(" 		groupId,								");
		query.append(" 		countryCode,							");
		query.append(" 		currencyCode,							");
		query.append(" 		fileEvent,								");
		query.append(" 		fileType,								");
		query.append(" 		ftpHostName,							");
		query.append(" 		ftpPort,								");
		query.append(" 		fileUserName,							");
		query.append(" 		filePassword,							");
		query.append("		ftpDirectory,							");
		query.append(" 		createdDate,							");
		query.append(" 		isActive								");
		query.append(" FROM											");
		query.append(" 		FTPServiceProvider 						");
		query.append(" WHERE										");
		query.append("	   spName = ?								");
		query.append(" AND groupId	= ?								");
		query.append(" AND countryCode = ?							");
		query.append(" AND currencyCode = ?							");
		query.append(" AND fileEvent = ?							");
		query.append(" AND fileType = ?								");
				
		params.add((String)ftpSPData.get(4));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(0));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(1));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(2));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(5));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(3));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)ftpSPData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFTPServiceProviderDataAdmin", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpSPData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}


	public ArrayList getFTPFileDetails(int ftpFileId,String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT                        	");  
			selectQry.append("		spId,                 		");//0   
			selectQry.append("		srNo,              			");//1   
			selectQry.append("		fileName,           		");//2   
			selectQry.append("		filePath,            		");//3   
			selectQry.append("		fileStatus,                	");//4   
			selectQry.append("		fileEvent,         			");//5   
			selectQry.append("		fileType,      				");//6   
			selectQry.append("		toFtpDirectory,				");//7   
			selectQry.append("		countryCode,     			");//8   
			selectQry.append("		currencyCode,        		");//9   
			selectQry.append("		ackFileName,           		");//10  
			selectQry.append("		ackFileCreatedDate,         ");//11  
			selectQry.append("		remark,           			");//12  
			selectQry.append("		recordCount,           		");//13  
			selectQry.append("		createdDate,				");//14  
			selectQry.append("		createdBy,					");//15  
			selectQry.append("		updatedDate,				");//16  
			selectQry.append("		updatedBy,					");//17  
			selectQry.append("		fileSize					");//18  
			selectQry.append("	FROM                          	");  
			selectQry.append("		FTPFileDetails         		");  
			selectQry.append("	WHERE                         	");  
			selectQry.append("		ftpFileId = ?              	");  
			selectQry.append("		AND groupId = ?             ");  

			params.add(ftpFileId);
			paramTypes.add(1);
			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getFTPFileDetails() ", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFTPFileDetails() ", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int updateFTPFileDetailsStatus(int ftpFileId,String status,String loginId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		query.append(" UPDATE FTPFileDetails SET					");
		query.append(" 		fileStatus = ?,							");
		query.append(" 		updatedDate = " + currentdatetime + ",				");
		query.append(" 		updatedBy = ?						 	");
		query.append(" 		WHERE						 			");
		query.append(" 		ftpFileId = ?						 	");
		query.append(" 		AND groupId = ?						 	");
		
				
		params.add(status);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(ftpFileId);
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);
			
		try
		{
			result = repository.executeQuery(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateFTPFileDetailsStatus", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}


	public int updateFTPUploadedFilePath(ArrayList ftpFileUpdateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ftpFileUpdateData.get(0));
		
		query.append(" UPDATE FTPFileDetails SET					");
		query.append(" 		filePath = ?,							");
		query.append(" 		fileSize = ?,							");
		query.append(" 		updatedDate = " + currentdatetime + ",				");
		query.append(" 		updatedBy = ?						 	");
		query.append(" 		WHERE						 			");
		query.append(" 		ftpFileId = ?						 	");
		query.append(" 		AND groupId = ?						 	");
		
				
		params.add(ftpFileUpdateData.get(3));
		paramTypes.add(0);
		params.add(ftpFileUpdateData.get(4));
		paramTypes.add(1);
		params.add(ftpFileUpdateData.get(1));
		paramTypes.add(0);
		params.add(ftpFileUpdateData.get(2));
		paramTypes.add(1);
		params.add(ftpFileUpdateData.get(0));
		paramTypes.add(0);
			
		try
		{
			result = repository.executeQuery(query, params, paramTypes,(String)ftpFileUpdateData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateFTPFileDetailsStatus", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpFileUpdateData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}



	public int updateFTPFileDetailsFileName(ArrayList ftpFileUpdateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ftpFileUpdateData.get(0));
		
		query.append(" UPDATE FTPFileDetails SET					");
		query.append(" 		fileName = ?,							");
		query.append(" 		filePath = ?,							");	
		query.append(" 		updatedDate = " + currentdatetime + ",				");
		query.append(" 		updatedBy = ?						 	");
		query.append(" 		WHERE						 			");
		query.append(" 		ftpFileId = ?						 	");
		query.append(" 		AND groupId = ?						 	");
		
				
		params.add(ftpFileUpdateData.get(3));
		paramTypes.add(0);
		params.add(ftpFileUpdateData.get(4));
		paramTypes.add(0);	
		params.add(ftpFileUpdateData.get(1));
		paramTypes.add(0);
		params.add(ftpFileUpdateData.get(2));
		paramTypes.add(1);
		params.add(ftpFileUpdateData.get(0));
		paramTypes.add(0);
			
		try
		{
			result = repository.executeQuery(query, params, paramTypes,(String)ftpFileUpdateData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateFTPFileDetailsStatus", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpFileUpdateData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int updateFTPAckFileDtls(int ftpFileId,String fileName,String loginId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		query.append(" UPDATE FTPFileDetails SET					");
		query.append(" 		ackFileName = ?,						");
		query.append(" 		ackFileCreatedDate = " + currentdatetime + ",			");
		query.append(" 		updatedDate = " + currentdatetime + ",				");
		query.append(" 		updatedBy = ?						 	");
		query.append(" 		WHERE						 			");
		query.append(" 		ftpFileId = ?						 	");
		query.append(" 		AND groupId = ?						 	");
		
				
		params.add(fileName);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(ftpFileId);
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);
			
		try
		{
			result = repository.executeQuery(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateFTPAckFileDtls", "FTPUtil.java", "FTPUtil", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int insertFTPFileDetails(ArrayList ftpFileDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insUpdQry		        = new StringBuffer();
		int insUpdRes		            = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ftpFileDetails.get(0));
		
		try
		{
			insUpdQry.append(" INSERT INTO FTPFileDetails (				");
			insUpdQry.append(" 	    spId,					");
			insUpdQry.append(" 	    groupId,				");
			insUpdQry.append(" 	    srNo,					");
			insUpdQry.append(" 	    fileName,				");
			insUpdQry.append("	    filePath,				");
			insUpdQry.append(" 	    fileStatus,				");
			insUpdQry.append(" 	    fileEvent,				");
			insUpdQry.append(" 	    fileType,				");
			insUpdQry.append(" 	    fileSize,				");
			insUpdQry.append("	    toFtpDirectory,			");
			insUpdQry.append(" 	    countryCode,			");
			insUpdQry.append(" 	    currencyCode,			");
			insUpdQry.append("	    createdDate,			");
			insUpdQry.append(" 	    createdBy,				");
			insUpdQry.append(" 	    updatedDate,			");
			insUpdQry.append(" 	    updatedBy	)			");
			insUpdQry.append(" VALUES (						");
			insUpdQry.append("	    ?,						");
			insUpdQry.append(" 	    ?,						");
			insUpdQry.append(" 	    ?,						");
			insUpdQry.append(" 	    ?,						");   
			insUpdQry.append("	    ?,						");
			insUpdQry.append(" 	    ?,						");
			insUpdQry.append(" 	    ?,						");
			insUpdQry.append(" 	    ?,						");   
			insUpdQry.append("	    ?,						");
			insUpdQry.append(" 	    ?,						");
			insUpdQry.append(" 	    ?,						");		
			insUpdQry.append(" 	    ?,						");		
			insUpdQry.append("	    " + currentdatetime + ",				");
			insUpdQry.append(" 	    ?,						");
			insUpdQry.append(" 	    " + currentdatetime + ",				");
			insUpdQry.append(" 	    ?	)					");  

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)ftpFileDetails.get(6));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(0));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(7));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(8));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(9));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(12));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(5));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(3));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(13));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(10));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(1));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(2));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(11));
			paramTypes.add(0);
			params.add((String)ftpFileDetails.get(11));
			paramTypes.add(0);

			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)ftpFileDetails.get(0))))
					insUpdRes = repository.retrieveIdentityOracle(insUpdQry, params, paramTypes, (String)ftpFileDetails.get(0), new String [] { "FTPFILEID" });
				else
					insUpdRes = repository.retrieveIdentity(insUpdQry, params, paramTypes,(String)ftpFileDetails.get(0));
			}
			catch (Throwable t) 
			{
					Logger.log("Error in insertFTPFileDetails", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpFileDetails.get(0));
				insUpdRes = -1;
			}
		}
		catch(Throwable t)
		{
				Logger.log("Error in insertFTPFileDetails", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpFileDetails.get(0));
			insUpdRes = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insUpdQry  = null;
		}

		return insUpdRes;
	}
	
	public ArrayList getFTPFileCount(ArrayList ftpFileData)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String groupId = (String)ftpFileData.get(0);
		query.append(" SELECT										");
		query.append(" 		COUNT(ftpFileId)						");
		query.append(" FROM											");
		query.append(" 		FTPFileDetails							");
		query.append(" WHERE										");
		query.append("	   groupId	= ?								");
		query.append(" AND countryCode = ?							");
		query.append(" AND currencyCode = ?							");
		query.append(" AND fileEvent = ?							");
		query.append(" AND fileType = ?								");
		query.append(" AND " + rgUtil.convertDateFormat("CONVERT(VARCHAR,createdDate,102)",groupId) + " = " + rgUtil.convertDateFormat("CONVERT(VARCHAR,GETDATE() - ?,102)",groupId) + "	");
		query.append(" AND spId = ?									 ");
				
		params.add((String)ftpFileData.get(0));
		paramTypes.add(0);
		params.add((String)ftpFileData.get(1));
		paramTypes.add(0);
		params.add((String)ftpFileData.get(2));
		paramTypes.add(0);
		params.add((String)ftpFileData.get(3));
		paramTypes.add(0);
		params.add((String)ftpFileData.get(4));
		paramTypes.add(0);
		params.add((String)ftpFileData.get(5));
		paramTypes.add(1);
		params.add((String)ftpFileData.get(6));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)ftpFileData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFTPFileCount", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpFileData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getFTPNotDwFiles(ArrayList ftpDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						");
		query.append("		a.ftpfileid,			");
		query.append("		a.srNo,					");
		query.append("		a.fileName,			    ");
		query.append("		a.fileStatus,			");
		query.append("		a.updatedDate			");
		query.append(" FROM							");
		query.append("		FTPFileDetails a,		");
		query.append("		FTPServiceProvider b	");
		query.append(" WHERE						");
		query.append("		a.spId = b.spId 		");
		query.append(" AND	 b.spName =? 			");		//'Paylynx'
		query.append(" AND	 b.countryCode=?		");
		query.append(" AND b.currencyCode=?			");
		query.append(" AND b.groupId=?			    ");
		query.append(" AND b.fileEvent = 'D'		");
		query.append(" AND b.ftpDirectory =? 		");//'/home/apiftp'
		query.append(" AND a.fileName IN ("+(String)ftpDetails.get(5)+")");//'/home/apiftp'
		query.append(" UNION						");
		query.append(" SELECT						");
		query.append("		a.ftpfileid,			");
		query.append("		a.srNo,					");
		query.append("		a.ackFileName,			");
		query.append("		a.fileStatus,			");
		query.append("		a.updatedDate			");
		query.append(" FROM							");
		query.append("		FTPFileDetails a,		");
		query.append("		FTPServiceProvider b	");
		query.append(" WHERE						");
		query.append("		a.spId = b.spId 		");
		query.append(" AND	 b.spName =? 			");		//'Paylynx'
		query.append(" AND	 b.countryCode=?		");
		query.append(" AND b.currencyCode=?			");
		query.append(" AND b.groupId=?			    ");
		query.append(" AND b.fileEvent = 'U'		");
		query.append(" AND b.ftpDirectory =? 		");//'/home/apiftp'
		query.append(" AND a.ackFileName IN ("+(String)ftpDetails.get(5)+")");//'/home/apiftp'
		

		params.add((String)ftpDetails.get(0));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(1));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(2));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(3));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(4));
		paramTypes.add(0);

		params.add((String)ftpDetails.get(0));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(1));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(2));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(3));
		paramTypes.add(0);
		params.add((String)ftpDetails.get(4));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)ftpDetails.get(3));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFTPNotDwFiles", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpDetails.get(3));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int modifyFTPServiceProviderData(ArrayList ftpSPData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ftpSPData.get(0));

		query.append(" UPDATE FTPServiceProvider SET				");
		query.append(" 		ftpHostName = ?,						");
		query.append(" 		ftpPort = ?,							");
		query.append(" 		fileUserName = ?,						");
		query.append(" 		filePassword = ?,						");
		query.append(" 		ftpDirectory = ?,						");
		query.append(" 		isActive = ?,							");
		query.append(" 		updatedDate = " + currentdatetime + ",				");
		query.append(" 		updatedBy = ?						 	");
		query.append(" 		WHERE						 			");
		query.append(" 			spId = ?						 	");
		query.append(" 			AND groupId = ?					 	");
			
				
		params.add((String)ftpSPData.get(2));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(3));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(4));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(5));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(6));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(7));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(1));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(8));
		paramTypes.add(0);
		params.add((String)ftpSPData.get(0));
		paramTypes.add(0);
			
		try
		{
			result = repository.executeQuery(query, params, paramTypes,(String)ftpSPData.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateFTPFileDetailsStatus", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, (String)ftpSPData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public String getKey(String groupId, String keyName, String serviceProvider)
	{
		String keyString = "";
		String keyStringProp = "";
		String keyStringDB = "";
		
		String providerKey = EnvProperties.getValue(groupId+"_"+serviceProvider+"_ADMIN_FTP_UPLOAD_PATH")+"Keys/"+keyName;
		File in = new File(providerKey);
		BufferedReader br = null;
		FileReader fr = null;
		if(in.exists())
		{
			try
			{
				fr = new FileReader(providerKey);
				br = new BufferedReader(fr);
				
				String sCurrentLine;
				
				br = new BufferedReader(fr);

				while ((sCurrentLine = br.readLine()) != null) 
				{
					keyStringProp = keyStringProp + sCurrentLine;
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getKey", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL,groupId);
				return "";
			}
			finally
			{
				try
				{
					if(br !=null)
					{
						br.close();
						br = null;
					}
					if(fr != null)
					{
						fr.close();
						fr = null;
					}
					if(in != null)
					{
						in = null;
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getKey while closing file objects", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL, groupId);
				}
				
			}
		}
		
		keyStringDB = getKeyFromDB(groupId, serviceProvider);
		
		if(!keyString.equals("") && !(keyStringDB.equals("")))
		{
			keyString = keyStringProp + keyStringDB;
		}
		
		return keyString;
	}
	
	public String getKeyFromDB(String groupId, String serviceProviderId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String resKey = "";

		query.append(" SELECT						");
		query.append("		a.keyContent		    ");
		query.append(" FROM							");
		query.append("		KeyFileDetails a		");
		query.append(" WHERE						");
		query.append("		a.groupId = ?			");
		query.append("	AND a.spId = ?		 		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(serviceProviderId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKeyFromDB", "FileTransfer.java", "FileTransfer", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}
		
		if(result != null && result.size() > 0)
		{
			resKey = (String)((String [])result.get(0))[0];
		}

		return resKey;
	}

}
