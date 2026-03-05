package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.EODDaemon;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(EODHandler.class)
public class EODHandlerBean implements EODHandler {
	
	private  SessionContext sessionContext = null;
	
	EODDaemon eodDaemon = new EODDaemon();
	
	public void proccessEOD(Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		eodDaemon.proccessEOD();
	}
	
	public int FERProgramCodeUpdate(String groupId, String rgtn,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return eodDaemon.FERProgramCodeUpdate(groupId, rgtn);
	}
	
	public int FERProgramCodeUpdate_hourly(String groupId, String rgtn,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return eodDaemon.FERProgramCodeUpdate_hourly(groupId, rgtn);
	}

	public int deadTansactionBox(String groupId, Map<String, String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return eodDaemon.deadTansactionBox(groupId);
	}
	
	public int deadTansactionBox_minutesDuration(String groupId, Map<String, String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return eodDaemon.deadTansactionBox_minutesDuration(groupId);
	}
	
	public int deactivateUserExchangeRateAlert(String groupId, Map<String, String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return eodDaemon.deactivateUserExchangeRateAlert(groupId);
	}
	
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

        return "EODHandlerBean -- Stateless Session Bean.";
    }

}
