package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.SourceOfFunds;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(SourceOfFundsHandler.class)
public class SourceOfFundsHandlerBean implements SourceOfFundsHandler {

	private  SessionContext sessionContext = null;

	SourceOfFunds srcFunds = new SourceOfFunds();
	
	public int addSourceOfFunds(ArrayList srcFundsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return srcFunds.addSourceOfFunds(srcFundsData);
	}
	
	public int modifySourceOfFunds(ArrayList srcFundsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return srcFunds.modifySourceOfFunds(srcFundsData);
	}
	
	public ArrayList getSourceOfFundsList(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return srcFunds.getSourceOfFundsList(groupId);
	}
	
	public ArrayList getGroupSourceOfFundsList(String groupId, String keyword,Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return srcFunds.getGroupSourceOfFundsList(groupId, keyword);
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

        return "SourceOfFundsHandlerBean -- Stateless Session Bean.";
    }
}
