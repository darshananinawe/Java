package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface TxnBulkUploadHandler {

	public int insertTxnBulkUploadData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateTxnBulkUploadData(ArrayList data, Map<String, String> requestThreadAttributes);

//	public Map<String, Object> getPayoutAgents(ArrayList data, Map<String, String> requestThreadAttributes);

	public int insertDocumentData(ArrayList uploadData, Map<String, String> requestThreadAttributes);

	public ArrayList checkIfFileExists(ArrayList uploadData, Map<String, String> requestThreadAttributes);

}
