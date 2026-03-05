/*
 * @(#)ProgramHandlerBean.java	22-May-2012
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

import com.api.remitGuru.component.domain.Program;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Program.java
 *
 *
 * @author		Shankar
 * @version 	1.00, 22-May-2012
 */

@Stateless
@Remote(ProgramHandler.class)
public class ProgramHandlerBean implements ProgramHandler{
	
	private  SessionContext sessionContext = null;

	Program program = new Program();
	
	public int addProgram(ArrayList programInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.addProgram(programInfo);
	}
	
	public int checkProgramExists(String programCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.checkProgramExists(programCode,groupId);
	}
	
	public ArrayList getProgramList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getProgramList(groupId);
	}
	
	public ArrayList getProgramDetails(String programCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getProgramDetails(programCode,groupId);
	}
	
	public int modifyProgram(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.modifyProgram(formData);
	}
	
	public int addCountryCurrencySendModeProgram(ArrayList countryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.addCountryCurrencySendModeProgram(countryCurrencyInfo);
	}
	
	public int checkCountryCurrencySendModeProgramExists(String countryCode, String currencyCode, String sendModeCode, String programCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.checkCountryCurrencySendModeProgramExists(countryCode,currencyCode,sendModeCode,programCode,groupId);
	}
	
	public ArrayList getCountryCurrencySendModeProgramList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getCountryCurrencySendModeProgramList(groupId);
	}
	
	public int mapGroupCountryCurrencySendModeProgram(ArrayList grpCntCurData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.mapGroupCountryCurrencySendModeProgram(grpCntCurData);
	}
	
	public int checkGroupCountryCurrencySendModeProgramExists(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.checkGroupCountryCurrencySendModeProgramExists(groupId,countryCode,currencyCode,sendModeCode,programCode);
	}
	
		
	public int modifyGroupCountryCurrencySendModeProgram(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.modifyGroupCountryCurrencySendModeProgram(grpCtryCurrencyInfo);
	}
	
    public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getGroupCountryCurrencySendModeProgramList(groupId);
	}
    
    public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, String countryCode, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getGroupCountryCurrencySendModeProgramList(groupId, countryCode);
	}
    
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, String countryCode, String channelId, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getGroupCountryCurrencySendModeProgramList(groupId, countryCode, channelId);
	}
 
    public ArrayList getGroupCountryCurrencySendModeProgram(String groupId, String countryCode, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getGroupCountryCurrencySendModeProgram(groupId, countryCode);
	}
    
    public ArrayList getGroupCountryCurrencySendModeProgramChannelList(String groupId, String countryCode, String channelId, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return program.getGroupCountryCurrencySendModeProgramChannelList(groupId, countryCode, channelId);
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

        return "ProgramHandlerBean -- Stateless Session Bean.";
    }
	
}



