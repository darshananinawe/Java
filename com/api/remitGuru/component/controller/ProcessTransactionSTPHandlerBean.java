package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.ProcessTransactionSTP;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
* This class is a Stateless Session Bean for MerchantPayment.java
*
*
*
* @author		Avenues
* @version 	1.00, 07-May-2013
*/

@Stateless
@Remote(ProcessTransactionSTPHandler.class)
public class ProcessTransactionSTPHandlerBean implements ProcessTransactionSTPHandler {

	private  SessionContext sessionContext = null;

	ProcessTransactionSTP processTransactionSTP = new ProcessTransactionSTP();	
	
	@Override
	public int processTransactionSTP(String rgtnList, String fromStatus, String toStatus, String processName, String groupId, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return processTransactionSTP.processTransactionSTP(rgtnList, fromStatus, toStatus, processName, groupId);
			 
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

        return "ProcessTransactionSTPHandlerBean -- Stateless Session Bean.";
    }	
	
}
