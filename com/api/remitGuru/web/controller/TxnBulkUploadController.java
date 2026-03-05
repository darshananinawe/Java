package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.TxnBulkUploadHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class TxnBulkUploadController implements WebController {

	Context ctx = null;
	TxnBulkUploadHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
			//	dh = (TxnBulkUploadHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(TxnBulkUploadHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "TxnBulkUploadController.java", "Controller", t, Logger.ERROR);
			}
		}
	}

	// Business Methods for Controller

	public int insertTxnBulkUploadData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertTxnBulkUploadData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnBulkUploadData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateTxnBulkUploadData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertDocumentData(ArrayList uploadData) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.insertDocumentData(uploadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList checkIfFileExists(ArrayList data) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.checkIfFileExists(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "TxnBulkUploadController -- WEB Contoller.";
	}

}
