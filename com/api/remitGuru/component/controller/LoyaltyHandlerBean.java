package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Loyalty;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(LoyaltyHandler.class)
public class LoyaltyHandlerBean implements LoyaltyHandler {
	
	private  SessionContext sessionContext = null;

	 Loyalty  loyalty = new  Loyalty();
	 
	public int addTxnLoyaltyDtls(ArrayList loyaltyDtls, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return loyalty.addTxnLoyaltyDtls(loyaltyDtls);
	}
	
	public ArrayList getLoyaltyType(String groupId, String loginId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return loyalty.getLoyaltyType(groupId, loginId, userId);
	}
	
	public ArrayList getDetailsRewards(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return loyalty.getDetailsRewards(groupId, userId);
	}
	
	public ArrayList getTotalBalancePoints(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return loyalty.getTotalBalancePoints(groupId, userId);
	}
	
	public String getCategeryWiseLoyalyValues(ArrayList valueData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return loyalty.getCategeryWiseLoyalyValues(valueData);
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

        return "LoyaltyHandlerBean -- Stateless Session Bean.";
    }
}
