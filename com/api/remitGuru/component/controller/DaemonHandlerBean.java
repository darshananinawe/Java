package com.api.remitGuru.component.controller;

import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.XeoparTxnStatusDeamon;

@Stateless
@Remote(DaemonHandler.class)
public class DaemonHandlerBean implements DaemonHandler {
	
	private  SessionContext sessionContext = null;
	
	XeoparTxnStatusDeamon xeoparTxnStatusDeamon =  new XeoparTxnStatusDeamon();
	
	
	public int xrTransactionStatusUpdate(String groupId,String txnStatusCode,String txnUpdatedStatus, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return xeoparTxnStatusDeamon.xrTransactionStatusUpdate(groupId,txnStatusCode,txnUpdatedStatus);
	}

}
