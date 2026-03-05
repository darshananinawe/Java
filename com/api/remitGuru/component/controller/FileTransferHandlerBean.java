/*
 * @(#)FileTransferHandlerBean.java	02-Sep-2013
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.FileTransfer;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for Account.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */

@Stateless
@Remote(FileTransferHandler.class)
public class FileTransferHandlerBean implements FileTransferHandler {
	
	private  SessionContext sessionContext = null;

	FileTransfer fileTransfer = new FileTransfer();

	@Override
	public ArrayList getFTPServiceProviderData(ArrayList ftpSPData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.getFTPServiceProviderData(ftpSPData);
	}

	@Override
	public ArrayList getFTPServiceProviderDataAdmin(ArrayList ftpSPData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.getFTPServiceProviderDataAdmin(ftpSPData);
	}
	
	@Override
	public ArrayList getFTPFileDetails(int ftpFileId, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.getFTPFileDetails(ftpFileId, groupId);
	}

	@Override
	public int updateFTPFileDetailsStatus(int ftpFileId, String status, String loginId, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.updateFTPFileDetailsStatus(ftpFileId, status, loginId, groupId);
	}

	@Override
	public int updateFTPUploadedFilePath(ArrayList ftpFileUpdateData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.updateFTPUploadedFilePath(ftpFileUpdateData);
	}

	@Override
	public int updateFTPFileDetailsFileName(ArrayList ftpFileUpdateData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.updateFTPFileDetailsFileName(ftpFileUpdateData);
	}

	@Override
	public int updateFTPAckFileDtls(int ftpFileId, String fileName,	String loginId, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.updateFTPAckFileDtls(ftpFileId, fileName, loginId, groupId);
	}

	@Override
	public int insertFTPFileDetails(ArrayList ftpFileDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.insertFTPFileDetails(ftpFileDetails);
	}

	@Override
	public ArrayList getFTPFileCount(ArrayList ftpFileData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.getFTPFileCount(ftpFileData);
	}

	@Override
	public ArrayList getFTPNotDwFiles(ArrayList ftpDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.getFTPNotDwFiles(ftpDetails);
	}
	@Override
	
	public int modifyFTPServiceProviderData(ArrayList ftpSPData,Map<String,String> threadAttributes)
	{		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return fileTransfer.modifyFTPServiceProviderData(ftpSPData);
	}

	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		this.sessionContext = sessionCtx;
	}	
		
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		//write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
	    * Used to print the String representation of this object.
	    *
	    */
	public String toString () {
	        return "FileTransferHandlerBean -- Stateless Session Bean.";
    }

	@Override
	public String getKey(String groupId, String keyName, String serviceProvider, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return fileTransfer.getKey(groupId, keyName, serviceProvider);
	}
	

}
