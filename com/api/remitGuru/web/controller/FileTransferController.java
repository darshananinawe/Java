/*
 * @(#)FileTransferController.java	14-May-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.FileTransferHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			FileTransferController

*  Class Description:	This class acts as a <b>Web Controller</b> for FileTransfer, forwards any request to SessionBean.

*  Methods List:   
*  
*   
	public ArrayList getFTPServiceProviderData(ArrayList ftpSPData);
	   
	public ArrayList getFTPFileDetails(int ftpFileId,String groupId);
	 
	public int updateFTPFileDetailsStatus(int ftpFileId,String status,String loginId,String groupId);

	public int updateFTPUploadedFilePath(ArrayList ftpFileUpdateData);
	
	public int updateFTPFileDetailsFileName(ArrayList ftpFileUpdateData);
	
	public int updateFTPAckFileDtls(int ftpFileId,String fileName,String loginId,String groupId);
	
	public int insertFTPFileDetails(ArrayList ftpFileDetails);
	
	public ArrayList getFTPFileCount(ArrayList ftpFileData);
	
	public ArrayList getFTPNotDwFiles(ArrayList ftpDetails);
	
	public int modifyFTPServiceProviderData(ArrayList ftpSPData);
	
						
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/groupTransferFilesListAction.jsp

*  Version:				1.00, 02-Sep-2013

*  Author:				Avenues  
*  
*/
public class FileTransferController implements WebController {
	
	
	Context 		ctx  	= null;
	FileTransferHandler	fth 		= null;	

	public void doLookUp() {

		if (fth == null) {
			
			try {
				//ctx = getContextObject(this);
				//fth = (FileTransferHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				fth = HandlerBeanConfig.get(FileTransferHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "FileTransferController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller
	
	public ArrayList getFTPServiceProviderData(ArrayList ftpSPData) throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.getFTPServiceProviderData(ftpSPData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getFTPServiceProviderDataAdmin(ArrayList ftpSPData) throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.getFTPServiceProviderDataAdmin(ftpSPData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	
	public ArrayList getFTPFileDetails(int ftpFileId,String groupId) throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.getFTPFileDetails(ftpFileId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFTPFileDetailsStatus(int ftpFileId,String status,String loginId,String groupId) throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.updateFTPFileDetailsStatus(ftpFileId,status,loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	

	public int updateFTPUploadedFilePath(ArrayList ftpFileUpdateData)throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.updateFTPUploadedFilePath(ftpFileUpdateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFTPFileDetailsFileName(ArrayList ftpFileUpdateData)throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.updateFTPFileDetailsFileName(ftpFileUpdateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFTPAckFileDtls(int ftpFileId,String fileName,String loginId,String groupId)throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.updateFTPAckFileDtls(ftpFileId,fileName,loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFTPFileDetails(ArrayList ftpFileDetails)throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.insertFTPFileDetails(ftpFileDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFTPFileCount(ArrayList ftpFileData)throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.getFTPFileCount(ftpFileData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFTPNotDwFiles(ArrayList ftpDetails)throws Throwable {     

		if (fth == null) {
			doLookUp();
		}
	
		return fth.getFTPNotDwFiles(ftpDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyFTPServiceProviderData(ArrayList ftpSPData) throws Throwable {
	
		if (fth == null) {
			doLookUp();
		}
	
		return fth.modifyFTPServiceProviderData(ftpSPData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getKey(String groupId, String keyName, String serviceProvider) throws Throwable {
		
		if (fth == null) {
			doLookUp();
		}
	
		return fth.getKey(groupId, keyName, serviceProvider, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// End Business Methods for Controller

	/**
	  * Used to print the String representation of this object.
	  *
	  */
	public String toString() { 

		return "FileTransferController -- WEB Contoller.";
	}
}
