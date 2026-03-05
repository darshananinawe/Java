package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.AccessApiIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(AccessApiIntegrationsHandler.class)
public class AccessApiIntegrationsHandlerBean implements AccessApiIntegrationsHandler {

	private SessionContext sessionContext = null;

	AccessApiIntegrations integrations = new AccessApiIntegrations();

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiPropDetails(groupId, apiName);
	}
	
	public int insertAccessApiCountries(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessApiCountries(accessData);
	}
	
	public int updateAccessApiCountries(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessApiCountries(accessData);
	}
	
	public int insertAccessApiCountryBanks(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessApiCountryBanks(accessData);
	}
	
	public int updateAccessApiCountryBanks(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessApiCountryBanks(accessData);
	}
	
	public int insertAccessApiNameEnquiry(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessApiNameEnquiry(accessData);
	}
	
	public int updateAccessApiNameEnquiry(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessApiNameEnquiry(accessData);
	}
	
	public int insertExtBankReqTxnDetails(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertExtBankReqTxnDetails(accessData);
	}
	
	public int insertExtBankReqFailTxnDetails(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertExtBankReqFailTxnDetails(accessData);
	}
	
	public int updateTfpinRelease(String groupId, String tfpin, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateTfpinRelease(groupId,tfpin);
	}

	public int checkDuplicateTxnRecvExists(String groupId, String extTxnId, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkDuplicateTxnRecvExists(groupId,extTxnId);
	}
	
	public int insertAccessApiAddPayment(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessApiAddPayment(accessData);
	}
	
	public int updateAccessApiAddPayment(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessApiAddPayment(accessData);
	}
	
	public int insertAccessApiPaymentFee(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessApiPaymentFee(accessData);
	}
	
	public int updateAccessApiPaymentFee(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessApiPaymentFee(accessData);
	}
	
	public int insertAccessFetchTransactions(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessFetchTransactions(accessData);
	}
	
	public int updateAccessFetchTransactions(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessFetchTransactions(accessData);
	}
	
	public int insertAccessTransactionStatus(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessTransactionStatus(accessData);
	}
	
	public int updateAccessTransactionStatus(ArrayList accessData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessTransactionStatus(accessData);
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

        return "AccessApiIntegrationsHandlerBean -- Stateless Session Bean.";
    }

}
