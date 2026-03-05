package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.ViAmericaIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			ViAmericaIntegrationController

*  Class Description:	This class acts as a <b>Web Controller</b> for Country, forwards any request to SessionBean.

*  Methods List:        

    public ArrayList getSenderDetails(String userId, String groupId)
    public int insertViaDetails(ArrayList viaData)
    public int updateViaDetails(ArrayList viaData)

*/

public class ViAmericaIntegrationController implements WebController{
	Context ctx  	 					= null;
	ViAmericaIntegrationHandler viah	= null;	

	public void doLookUp() {

		if (viah == null) {
			
			try {
				//ctx = getContextObject(this);
				//viah = (ViAmericaIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				viah = HandlerBeanConfig.get(ViAmericaIntegrationHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ViAmericaIntegrationController.java", "ViAmericaIntegrationController", t, Logger.ERROR);
			}
		}
	}

	// Business Methods for Controller
	
	public ArrayList getSenderDetails(String userId, String groupId) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getSenderDetails(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertViaDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.insertViaDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateViaDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.updateViaDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public HashMap<String, String> getApiPropDetails(String groupId, String apiname) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getApiPropDetails(groupId, apiname, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getReceiverDetails(String userId, String groupId, String nickName) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getReceiverDetails(userId, groupId, nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateViAmericaReceiverId(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.updateViAmericaReceiverId(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public String getViaAmericaTransactionId(ArrayList txnData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getViaAmericaTransactionId(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int deleteViaDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.deleteViaDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getCookieDetails(String apiName, String userId, String groupId) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getCookieDetails(apiName, userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateCookieDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.updateCookieDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getClientHeadersDetails(String apiName, String userId, String groupId) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getClientHeadersDetails(apiName, userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertViaPagosDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.insertViaPagosDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateViaPagosDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.updateViaPagosDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getViapagosDetails(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.getViapagosDetails(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateViaDetailsInfo(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.updateViaDetailsInfo(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertViaDetails_activity(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.insertViaDetails_activity(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateViaDetails_activity(ArrayList viaData) {
		if (viah == null) {
			doLookUp();
		}
	
		return viah.updateViaDetails_activity(viaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller
}
