package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.AlfaNowIntegrations;

@Stateless
@Remote(AlfaNowIntegrationsHandler.class)
public class AlfaNowIntegrationsHandlerBean implements AlfaNowIntegrationsHandler {

	private SessionContext sessionContext = null;

	AlfaNowIntegrations integrations = new AlfaNowIntegrations();

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiPropDetails(groupId, apiName);
	}

	public int insertAlfaNowData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAlfaNowData(data);
	}

	public int updateAlfaNowData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAlfaNowData(data);
	}

	public Map<String, Object> getPayoutAgents(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getPayoutAgents(data);
	}

	public Map<String, Object> getPayoutAgentBranches(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getPayoutAgentBranches(data);
	}

	public Map<String, Object> transactionInitialize(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.transactionInitialize(data);
	}

	public Map<String, Object> transactionValidation(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.transactionValidation(data);
	}

	public Map<String, Object> transactionConfirmation(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.transactionConfirmation(data);
	}

	public ArrayList getDisbursementPayoutDetails(String groupId, String rgtn, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getDisbursementPayoutDetails(groupId, rgtn);
	}

	public Map<String, String> updateDisbursementPayoutStatus(String groupId, String updatedBy, String rgtn, String statusCode, String statusRemarks, ArrayList RecvRequestAltDtlsData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateDisbursementPayoutStatus(groupId, updatedBy, rgtn, statusCode, statusRemarks, RecvRequestAltDtlsData);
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
