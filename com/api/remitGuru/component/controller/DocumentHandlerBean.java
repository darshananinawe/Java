/*
 * @(#)DocumentHandlerBean.java	04-May-2012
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

import com.api.remitGuru.component.domain.Document;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for Document.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */
 
@Stateless
@Remote(DocumentHandler.class)
public class DocumentHandlerBean implements DocumentHandler {
	
	private  SessionContext sessionContext = null;

	Document document = new Document();
	
	public int addDocumentMaster(ArrayList DocData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.addDocumentMaster(DocData);
	}
	
	public ArrayList getDocList(String groupId,String idFor,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.getDocList(groupId,idFor);
	}
	
	public int updateUserDocList(ArrayList updateDocReqParam,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return document.getUpdateUserDocList(updateDocReqParam);
	}
	
	public ArrayList getDocCountryMapList(String groupId,String idFor,String countryCode,String txnProof,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.getDocCountryMapList(groupId,idFor,countryCode,txnProof);
	}
	
	public ArrayList getDocDetails(String docId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.getDocDetails(docId,groupId);
	}
	
	public int modifyDoc(ArrayList docData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.modifyDoc(docData);
	}
	
	public int addGroupCountryDocuments(ArrayList docInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.addGroupCountryDocuments(docInfo);
	}
	
	public int modifyGroupCountryDoc(ArrayList docData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return document.modifyGroupCountryDoc(docData);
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

        return "DocumentHandlerBean -- Stateless Session Bean.";
    }
	
}	