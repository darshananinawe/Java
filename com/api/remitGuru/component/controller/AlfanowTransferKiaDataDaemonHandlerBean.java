package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.AlfanowTransferKiaData;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(AlfanowTransferKiaDataDaemonHandler.class)
public class AlfanowTransferKiaDataDaemonHandlerBean implements  AlfanowTransferKiaDataDaemonHandler{

	private  SessionContext sessionContext = null;
	AlfanowTransferKiaData AlfanowTransferKiaData = new AlfanowTransferKiaData();
	
	//--------------- Start OF BUSINESS METHODS ------------------------
	
	public String processTransferKiaData(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return AlfanowTransferKiaData.processTransferKiaData(groupId);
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

	        return "AlfanowTransferKiaDataDaemonHandlerBean -- Stateless Session Bean.";
	    }	



}
