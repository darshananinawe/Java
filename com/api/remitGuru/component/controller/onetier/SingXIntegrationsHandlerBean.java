package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.controller.SingXIntegrationsHandler;
import com.api.remitGuru.component.domain.SingXIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class SingXIntegrationsHandlerBean implements SingXIntegrationsHandler{
	SingXIntegrations singXIntegrations = new SingXIntegrations();
	
	//--------------- START OF BUSINESS METHODS ------------------------
	
	public int insertSingXDetails(ArrayList singXData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return singXIntegrations.insertSingXDetails(singXData);
	}
	
	public int updateSingXDetails(ArrayList singXData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return singXIntegrations.updateSingXDetails(singXData);
	}

	public int updateReceiverSingxStatus(ArrayList updRecData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return singXIntegrations.updateReceiverSingxStatus(updRecData);
	}

	public int updateSingxCustomerId(ArrayList updRecData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return singXIntegrations.updateSingxCustomerId(updRecData);
	}
	//--------------- END OF BUSINESS METHODS ------------------------
	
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

        return "SingXIntegrationsHandlerBean -- Stateless Session Bean.";
    }
}
