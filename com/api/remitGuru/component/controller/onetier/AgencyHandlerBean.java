package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;
import com.api.remitGuru.component.controller.AgencyHandler;
import com.api.remitGuru.component.domain.Agency;
import com.api.remitGuru.component.util.EJBThreadUtil;


public class AgencyHandlerBean implements AgencyHandler {
	
	Agency agn = new Agency();

	public int checkAgencyExists(String groupId, String agencyName,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return agn.checkAgencyExists(groupId, agencyName);
	}
	
	public int createAgency(ArrayList formData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return agn.createAgency(formData);
	}
	
	public ArrayList getAgencyList(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return agn.getAgencyList(groupId);
	}
	
	public ArrayList getBranchList(String groupId, String agencyId, String isActive,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return agn.getBranchList(groupId,agencyId,isActive);
	}
	public ArrayList getAgencyDts(String groupId, String agencyId,String recordStatus, String isActive,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return agn.getAgencyDts(groupId,agencyId,recordStatus,isActive);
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

        return "AgencyHandlerBean -- Stateless Session Bean.";
    }
}
