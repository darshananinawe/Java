package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.LuluIntegration;

@Stateless
@Remote(LuluIntegrationHandler.class)
public class LuluIntegrationHandlerBean implements LuluIntegrationHandler {

	private SessionContext sessionContext = null;

	LuluIntegration integrations = new LuluIntegration();

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiPropDetails(groupId, apiName);
	}

	public int insertLuluData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertLuluData(data);
	}

	public int updateLuluData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateLuluData(data);
	}

	public Map<String, Object> getAccessToken(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getAccessToken(data);
	}

	public Map<String, Object> getCodes(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCodes(data);
	}

	public Map<String, Object> onBoarding(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.onBoarding(data);
	}

	public Map<String, Object> getServiceCorridor(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getServiceCorridor(data);
	}

	public Map<String, Object> getRates(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRates(data);
	}

	public Map<String, Object> getMasterBanks(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getMasterBanks(data);
	}

	public Map<String, Object> getMasterBranches(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getMasterBranches(data);
	}

	public Map<String, Object> createTransaction(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.createTransaction(data);
	}

	public Map<String, Object> createQuote(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.createQuote(data);
	}

	public Map<String, Object> confirmTransaction(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.confirmTransaction(data);
	}

	public Map<String, Object> uaepassPresentation(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.uaepassPresentation(data);
	}

	public Map<String, Object> lookup(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.lookup(data);
	}

	public Map<String, Object> checkAvailablity(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkAvailablity(data);
	}

	public Map<String, Object> enquireTransaction(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.enquireTransaction(data);
	}
	
	public Map<String, Object> getLuluAPIDetails(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getLuluAPIDetails(data);
	}

	public String getLuluCustomerNumber(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getLuluCustomerNumber(data);
	}

	public int updateLuluTransactionDetails(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateLuluTransactionDetails(data);
	}

	public Map<String, Object> requestEkyc(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.requestEkyc(data);
	}

	public Map<String, Object> lookupV2(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.lookupV2(data);
	}

	public Map<String, Object> onBoardingV2(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.onBoardingV2(data);
	}

	// --------------- END OF BUSINESS METHODS ------------------------

	// Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException {
		this.sessionContext = sessionCtx;
	}

	// Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		// write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		// read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
	 * Used to print the String representation of this object.
	 *
	 */
	public String toString() {

		return "IntegerationsHandlerBean -- Stateless Session Bean.";
	}

}
