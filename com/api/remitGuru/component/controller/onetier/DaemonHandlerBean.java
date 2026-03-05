package com.api.remitGuru.component.controller.onetier;

import java.util.Map;

import com.api.remitGuru.component.controller.DaemonHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.XeoparTxnStatusDeamon;

public class DaemonHandlerBean implements DaemonHandler {
	
	XeoparTxnStatusDeamon xeoparTxnStatusDeamon =  new XeoparTxnStatusDeamon();
	
	
	public int xrTransactionStatusUpdate(String groupId,String txnStatusCode,String txnUpdatedStatus, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return xeoparTxnStatusDeamon.xrTransactionStatusUpdate(groupId,txnStatusCode,txnUpdatedStatus);
	}

}
