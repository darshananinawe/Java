/*
 * @(#)StatusHandlerBean.java	5/3/2012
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

import com.api.remitGuru.component.domain.CreateTransferFile;
import com.api.remitGuru.component.domain.TransferFileGenerate;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

@Stateless
@Remote(TransferFileGenerateHandler.class)
public class TransferFileGenerateHandlerBean  implements TransferFileGenerateHandler{
	
	private  SessionContext sessionContext = null;
	
	TransferFileGenerate trfFileGenerate = new TransferFileGenerate();
	
	public String downloadFile(ArrayList fileGenerateInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		String downloadTrfFile = null;
		CreateTransferFile createTrfFile = null;
		String classId = "";
		
		try{
			classId = CreateTransferFile.getBankFileClassId(fileGenerateInfo);		
		}
		catch(Exception t)
		{
			classId = "";
			Logger.log("Error in downloadFile while getting classId : " + classId, "TransferFileGenerateHandlerBean.java", "TransferFileGenerateHandlerBean", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		if (!classId.equals(""))
		{
			try
			{
				Class c = Class.forName(classId);			
				
				createTrfFile 	= (CreateTransferFile)c.newInstance();
				downloadTrfFile = createTrfFile.downloadFile(fileGenerateInfo);				
			}
			catch(Exception t)
			{
				downloadTrfFile = null;
				Logger.log("Error in downloadFile classId : " + classId, "TransferFileGenerateHandlerBean.java", "TransferFileGenerateHandlerBean", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		else
		{
			Logger.log("classId not found : " + classId, "TransferFileGenerateHandlerBean.java", "TransferFileGenerateHandlerBean", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));			
		}
		
		return downloadTrfFile;
	}
	
	public ArrayList getTransferFilesList(ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.getTransferFilesList(fileInfo);
	}

	public int checkTransactionDealRateRgtnExists(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.checkTransactionDealRateRgtnExists(rgtn, groupId);
	}

	public int insertTransactionDealRate(ArrayList addTxnInfo,ArrayList rgtnList, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.insertTransactionDealRate(addTxnInfo,rgtnList);
	}
	
	public ArrayList getTransferNo(String detailNo, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.getTransferNo(detailNo, groupId);
	}
	
	public ArrayList getAchTransferFilesList(ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.getAchTransferFilesList(fileInfo);
	}
	
	public ArrayList getTransferFileTxnDetails(String srNo, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.getTransferFileTxnDetails(srNo, groupId);
	}
	
	public ArrayList getTransferFileAchAccDetails(String srNo, String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return trfFileGenerate.getTransferFileAchAccDetails(srNo, groupId);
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

		return "TransferFileGenerateHandlerBean -- Stateless Session Bean.";
	}

}
