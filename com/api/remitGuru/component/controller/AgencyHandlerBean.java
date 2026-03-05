package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Agency;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(AgencyHandler.class)
public class AgencyHandlerBean implements AgencyHandler {
	
	private  SessionContext sessionContext = null;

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

        return "AgencyHandlerBean -- Stateless Session Bean.";
    }
}
