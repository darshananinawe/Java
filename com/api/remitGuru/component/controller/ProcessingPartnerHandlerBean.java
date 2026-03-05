package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.ProcessingPartner;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(ProcessingPartnerHandler.class)
public class ProcessingPartnerHandlerBean  implements ProcessingPartnerHandler{

	private  SessionContext sessionContext = null;
	
	ProcessingPartner procPartner = new ProcessingPartner();
	
	public ArrayList getCntCurProcessingPartnerDtls(ArrayList al,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return procPartner.getCntCurProcessingPartnerDtls(al);
	}
	
	public String getProcPartnerFromRGTN(String groupId,String rgtn,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return procPartner.getProcPartnerFromRGTN(groupId,rgtn);
	}

	public ArrayList getMapErrorCodeFromProcPartnerError(ArrayList al,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return procPartner.getMapErrorCodeFromProcPartnerError(al);
	}

	public ArrayList getErrorCodeMapDetails(String groupId, String procPartners, String errorCode,String errorDesc, Map<String,String> threadAttributes)
	 {		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return procPartner.getErrorCodeMapDetailsData(groupId,procPartners,errorCode,errorDesc);
	 }
	
     public ArrayList getAllProcessingPartnerRate(ArrayList al,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return procPartner.getAllProcessingPartnerRate(al);
	}
	
	/*@Override
	public ArrayList getCntCurProcessingPartnerDtls(ArrayList al) {
		// TODO Auto-generated method stub
		return null;
	}*/
}
