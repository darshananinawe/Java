/*
 * @(#)DocumentController.java	14-May-2012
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

import com.api.remitGuru.component.controller.DocumentHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			DocumentController

*  Class Description:	This class acts as a <b>Web Controller</b> for Account, forwards any request to SessionBean.

*  Methods List:   
*  
*   
	public int addDocumentMaster(ArrayList DocData);
	
	public ArrayList getDocList(String groupId ,String idFor);
	
	public ArrayList getDocDetails(String docId, String groupId);
	
	public int modifyDoc(ArrayList docData);
	
	public int addGroupCountryDocuments(ArrayList docInfo);
	
	public int modifyGroupCountryDoc(ArrayList docData);
						
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addDocumentMaster.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar  
*  
*/
public class DocumentController implements WebController {
	
	
	Context 		ctx  		= null;
	DocumentHandler	dh 		= null;	

	public void doLookUp() {

		if (dh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dh = (DocumentHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(DocumentHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "DocumentController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller

	
	public int addDocumentMaster(ArrayList DocData)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addDocumentMaster(DocData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getDocList(String groupId,String idFor)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDocList(groupId,idFor, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUserDocList(ArrayList updateDocReqParam)throws Throwable {
	
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateUserDocList(updateDocReqParam, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDocCountryMapList(String groupId,String idFor, String countryCode,String txnProof)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDocCountryMapList(groupId,idFor,countryCode,txnProof, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDocDetails(String docId, String groupId)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDocDetails(docId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public int modifyDoc(ArrayList docData)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.modifyDoc(docData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	 
	public int addGroupCountryDocuments(ArrayList docInfo)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addGroupCountryDocuments(docInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public int modifyGroupCountryDoc(ArrayList docData)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.modifyGroupCountryDoc(docData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	 		
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "DocumentController -- WEB Contoller.";
	}
	
}