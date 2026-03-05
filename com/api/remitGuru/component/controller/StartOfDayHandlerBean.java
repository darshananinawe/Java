package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.StartOfDayDaemon;

@Stateless
@Remote(StartOfDayHandler.class)
public class StartOfDayHandlerBean implements StartOfDayHandler {

	private  SessionContext sessionContext = null;
	
	StartOfDayDaemon sodDaemon = new StartOfDayDaemon();
	
	public void proccessSOD(Map<String,String> threadAttributes) {
		
		sodDaemon.proccessSOD();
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

        return "StartOfDayHandlerBean -- Stateless Session Bean.";
    }

}
