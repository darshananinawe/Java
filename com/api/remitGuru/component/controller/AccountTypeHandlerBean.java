package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.AccountType;
import com.api.remitGuru.component.util.EJBThreadUtil;


@Stateless
@Remote(AccountTypeHandler.class)
public class AccountTypeHandlerBean implements AccountTypeHandler {
	
	private  SessionContext sessionContext = null;

	AccountType accountType = new AccountType();
	
	public ArrayList getAccountTypeFromConstCode(String groupId,String constCode,String subConstCode,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return accountType.getAccountTypeFromConstCode(groupId,constCode,subConstCode);
	}
	
	public ArrayList getBeneStatusCode(String groupId,String statusCode,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return accountType.getBeneStatusCode(groupId,statusCode);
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

        return "AccountHandlerBean -- Stateless Session Bean.";
    }
	
}	
