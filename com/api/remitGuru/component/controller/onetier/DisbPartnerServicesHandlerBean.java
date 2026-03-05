package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.controller.DisbPartnerServicesHandler;
import com.api.remitGuru.component.domain.DisbPartnerServicesDomain;

public class DisbPartnerServicesHandlerBean implements DisbPartnerServicesHandler {

	DisbPartnerServicesDomain integrations = new DisbPartnerServicesDomain();

	public ArrayList getQuoteDetails(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getQuoteDetails(data);
	}
	
	public ArrayList processDisbursementAtTxnBooking(String groupId, String rgtn, String apiType, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.processDisbursementAtTxnBooking(groupId, rgtn, apiType);
		
	}

	// --------------- END OF BUSINESS METHODS ------------------------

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

		return "DisbPartnerServicesHandlerBean -- Stateless Session Bean.";
	}

}
