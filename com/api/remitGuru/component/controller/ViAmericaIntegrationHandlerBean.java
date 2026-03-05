package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.domain.ViAmericaIntegrations;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(ViAmericaIntegrationHandler.class)
public class ViAmericaIntegrationHandlerBean implements ViAmericaIntegrationHandler{
	
	ViAmericaIntegrations viAmericaIntegrations = new ViAmericaIntegrations();
	private  SessionContext sessionContext = null;
	
	public ArrayList getSenderDetails(String userId, String groupId, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getSenderDetails(userId,groupId);
	}

	public int insertViaDetails(ArrayList viaData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.insertViaDetails(viaData);
	}

	public int updateViaDetails(ArrayList viaData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.updateViaDetails(viaData);
	}

	public HashMap<String, String> getApiPropDetails(String groupId, String apiname, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getApiPropDetails(groupId, apiname);
	}
	
	public ArrayList getReceiverDetails(String userId, String groupId, String nickName,	Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getReceiverDetails(userId, groupId,nickName);
	}
	
	public int updateViAmericaReceiverId(ArrayList viaData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.updateViAmericaReceiverId(viaData);
	}
	
	public String getViaAmericaTransactionId(ArrayList txnData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getViaAmericaTransactionId(txnData);
	}	

	public int deleteViaDetails(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.deleteViaDetails(viaData);
	}
	
	public String getCookieDetails(String apiName, String userId, String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getCookieDetails(apiName, userId, groupId);
	}

	public int updateCookieDetails(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.updateCookieDetails(viaData);
	}

	public String getClientHeadersDetails(String apiName, String userId, String groupId,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getClientHeadersDetails(apiName, userId, groupId);
	}

	public int insertViaPagosDetails(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.insertViaPagosDetails(viaData);
	}

	public int updateViaPagosDetails(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.updateViaPagosDetails(viaData);
	}

	public String getViapagosDetails(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.getViapagosDetails(viaData);
	}

	public int updateViaDetailsInfo(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.updateViaDetailsInfo(viaData);
	}

	public int insertViaDetails_activity(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.insertViaDetails_activity(viaData);
	}

	public int updateViaDetails_activity(ArrayList viaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return viAmericaIntegrations.updateViaDetails_activity(viaData);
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

        return "ViAmericaIntegrationHandlerBean -- Stateless Session Bean.";
    }
}
