package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.WizzFinancialIntegration;

@Stateless
@Remote(WizzFinancialIntegrationsHandler.class)
public class WizzFinancialIntegrationsHandlerBean implements WizzFinancialIntegrationsHandler{

	private SessionContext sessionContext = null;
	
	WizzFinancialIntegration wizz = new WizzFinancialIntegration();

	@Override
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,
			Map<String, String> requestThreadAttributes) {
		return wizz.getApiPropDetails(groupId, apiName);
	}

	@Override
	public int insertWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes) {
		return wizz.insertWizzApiDetails(insData);
	}

	@Override
	public int updateWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes) {
		return wizz.updateWizzApiDetails(insData);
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
}
