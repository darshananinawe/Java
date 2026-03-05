package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.YodleeIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class YodleeIntegrationsController implements WebController {
	Context ctx  = null;
	YodleeIntegrationsHandler yh = null;	

	public void doLookUp() {

		if (yh == null) {
			
			try {
				//ctx = getContextObject(this);
				//yh = (YodleeIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				yh = HandlerBeanConfig.get(YodleeIntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "YodleeIntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) {
	if (yh == null) {
		doLookUp();
	}

	return yh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
}
	
	
	public int insertYodleeCobData(ArrayList yodleeCOBData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertYodleeCobData(yodleeCOBData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateCobrandDetails(ArrayList yodleeData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateCobrandDetails(yodleeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList geACHAccDetails(String achAccId, String groupId) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.geACHAccDetails(achAccId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertYodleeData(ArrayList senderData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertYodleeData(senderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateYodleeData(ArrayList yodleeData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateYodleeData(yodleeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnYodleeData(String groupId, String userId, String achAccId) {
		if (yh == null) {
			doLookUp();
		}
		
		return yh.getTxnYodleeData(groupId, userId, achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getTxnYodleeAttemptCount(String groupId, String userId, String achAccId) {
		
		if (yh == null) {
			doLookUp();
		}
		
		return yh.getTxnYodleeAttemptCount(groupId, userId, achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateYodleeResponseData(ArrayList yodleeData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateYodleeResponseData(yodleeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGenTokenData(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertGenTokenData(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateGenTokenData(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateGenTokenData(exrateData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertYodleeDtls(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertYodleeDtls(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateYodleeCallbackResponseDtls(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateYodleeCallbackResponseDtls(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertGetVerifiedAccounts(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertGetVerifiedAccounts(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateGetVerifiedAccounts(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateGetVerifiedAccounts(exrateData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertGetAccountDetails(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertGetAccountDetails(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateGetAccountDetails(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateGetAccountDetails(exrateData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertYodProviderIdIntDtls(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertYodProviderIdIntDtls(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateYodProviderIdIntDtls(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateYodProviderIdIntDtls(exrateData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getProviderList(String groupId, String countryCode,String keyword) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.getProviderList(groupId,countryCode,keyword,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getYodleeProviderDetails(String groupId, String countryCode,String providerId) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.getYodleeProviderDetails(groupId,countryCode,providerId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getYodleeAcctVerAttemptCount(String groupId, String userId, String achAccId) {
		
		if (yh == null) {
			doLookUp();
		}
		
		return yh.getYodleeAcctVerAttemptCount(groupId, userId, achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getYodleeIdDetails(String groupId, String countryCode,String providerId) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.getYodleeIdDetails(groupId,countryCode,providerId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAchIdAgaintsYodleeId(ArrayList<String> exrateData) {
		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateAchIdAgaintsYodleeId(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
