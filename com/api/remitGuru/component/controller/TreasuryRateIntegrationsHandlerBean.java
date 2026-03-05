package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.TreasuryRateIntegrations;

@Stateless
@Remote(TreasuryRateIntegrationsHandler.class)
public class TreasuryRateIntegrationsHandlerBean implements TreasuryRateIntegrationsHandler {

	private SessionContext sessionContext = null;

	TreasuryRateIntegrations integrations = new TreasuryRateIntegrations();

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiPropDetails(groupId, apiName);
	}

	public int insertTreasuryRateData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertTreasuryRateData(data);
	}

	public int updateTreasuryRateData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateTreasuryRateData(data);
	}

	public Map<String, Object> getRateDetails(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRateDetails(data);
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
