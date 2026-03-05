package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.UPIIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.UPIIntegrations;

public class UPIIntegrationsHandlerBean implements UPIIntegrationsHandler {

	UPIIntegrations integrations = new UPIIntegrations();

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiPropDetails(groupId, apiName);
	}

	public int insertUPIData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertUPIData(data);
	}

	public int updateUPIData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateUPIData(data);
	}

	public Map<String, Object> oauth2ClientHandshake(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.oauth2ClientHandshake(data);
	}

	public Map<String, Object> getAccessToken(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getAccessToken(data);
	}

	public Map<String, Object> refreshToken(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.refreshToken(data);
	}

	public Map<String, Object> checkVPA(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkVPA(data);
	}

	public Map<String, Object> getBankList(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getBankList(data);
	}
	
	public Map<String, Object> verifyVPAUsingLastMilesAPI(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.verifyVPAUsingLastMilesAPI(data);
	}

//	public Map<String, Object> getAccountNumberListFromMobileNumberForM2P(ArrayList data, Map<String, String> threadAttributes) {
//
//		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
//		return integrations.getAccountNumberListFromMobileNumberForM2P(data);
//	}
//
//	public Map<String, Object> m2pPayTransaction(ArrayList data, Map<String, String> threadAttributes) {
//
//		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
//		return integrations.m2pPayTransaction(data);
//	}
//
//	public Map<String, Object> transactionStatusEnquiry(ArrayList data, Map<String, String> threadAttributes) {
//
//		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
//		return integrations.transactionStatusEnquiry(data);
//	}

	// --------------- END OF BUSINESS METHODS ------------------------

	// Implementing SessionBeanInterface methods.....//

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
