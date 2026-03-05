package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.TxnBulkUpload;

@Stateless
@Remote(TxnBulkUploadHandler.class)
public class TxnBulkUploadHandlerBean implements TxnBulkUploadHandler {

	private SessionContext sessionContext = null;

	TxnBulkUpload integrations = new TxnBulkUpload();

	public int insertTxnBulkUploadData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertTxnBulkUploadData(data);
	}

	public int updateTxnBulkUploadData(ArrayList data, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateTxnBulkUploadData(data);
	}

//	public Map<String, Object> getPayoutAgents(ArrayList data, Map<String, String> threadAttributes) {
//
//		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
//		return integrations.getPayoutAgents(data);
//	}

	public int insertDocumentData(@SuppressWarnings("rawtypes") ArrayList uploadData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return integrations.insertDocumentData(uploadData);
	}

	public ArrayList checkIfFileExists(@SuppressWarnings("rawtypes") ArrayList data, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return integrations.checkIfFileExists(data);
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
