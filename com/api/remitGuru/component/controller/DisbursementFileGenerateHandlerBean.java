/*
 * @(#)DisbursementFileHandlerBean.java	10/05/2012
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

import com.api.remitGuru.component.domain.CreateDisbursementFile;
import com.api.remitGuru.component.domain.DisbursementFileGenerate;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

@Stateless
@Remote(DisbursementFileGenerateHandler.class)
public class DisbursementFileGenerateHandlerBean  implements DisbursementFileGenerateHandler{
	
	private  SessionContext sessionContext = null;
	
	DisbursementFileGenerate drfFileGenerate = new DisbursementFileGenerate();
	
	public String downloadFile(ArrayList fileGenerateInfo,Map<String,String> threadAttributes){
		
		String downloadDrfFile = null;
		CreateDisbursementFile createDrfFile = null;

		String classId = "";
		
		try{
			classId = CreateDisbursementFile.getBankFileClassId(fileGenerateInfo);		
		}
		catch(Exception t)
		{
			classId = "";
			Logger.log("Error in downloadFile while getting classId : " + classId, "DisbursementFileGenerateHandlerBean.java", "DisbursementFileGenerateHandlerBean", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		if (!classId.equals(""))
		{
			try
			{
				Class c = Class.forName(classId);			
				
				createDrfFile 	= (CreateDisbursementFile)c.newInstance();
				downloadDrfFile = createDrfFile.downloadFile(fileGenerateInfo);				
			}
			catch(Exception t)
			{
				downloadDrfFile = null;
				Logger.log("Error in downloadFile classId : " + classId, "DisbursementFileGenerateHandlerBean.java", "DisbursementFileGenerateHandlerBean", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		else
		{
			Logger.log("classId not found : " + classId, "DisbursementFileGenerateHandlerBean.java", "DisbursementFileGenerateHandlerBean", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));			
		}
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return downloadDrfFile;
	}
	
	public ArrayList getDisbursementExcelFileData(ArrayList fileGenerateInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return drfFileGenerate.getDisbursementExcelFileData(fileGenerateInfo);
	}
	
	public ArrayList getTransactionDebitExcelFileData(ArrayList disbursementData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return drfFileGenerate.getTransactionDebitExcelFileData(disbursementData);
	}	
	
	public ArrayList getDisbursementExcelFileDataPull(ArrayList txnData, ArrayList userData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return drfFileGenerate.getDisbursementExcelFileDataPull(txnData,userData);
	}
	
	public ArrayList getDisbursementExcelFileDataKKBK(ArrayList fileGenerateInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return drfFileGenerate.getDisbursementExcelFileDataKKBK(fileGenerateInfo);
	}
	
	public ArrayList getTransactionDebitExcelFileDataKKBK(ArrayList disbursementData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return drfFileGenerate.getTransactionDebitExcelFileDataKKBK(disbursementData);
	}
	
	public ArrayList calculateServiceTax(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String amountINR,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return drfFileGenerate.calculateServiceTax( groupId,  sendCountryCode,  sendCurrencyCode,  recvCountryCode,  recvCurrencyCode,  amountINR);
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

		return "DisbursementFileGenerateHandlerBean -- Stateless Session Bean.";
	}

}
