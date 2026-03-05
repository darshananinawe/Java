package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.IntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class IntegrationsController implements WebController {
	
	
	Context 		ctx  		= null;
	IntegrationsHandler	dh 		= null;	

	public void doLookUp() {

		if (dh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dh = (IntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(IntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "IntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	
	
	public int insertIMPSData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIMPSData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMPSData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateIMPSData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCIData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCIData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCIData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCIData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkJumioNetverifyDataExists(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.checkJumioNetverifyDataExists(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertNetverifyInitiateData(ArrayList jumioNetverifyInfo) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertNetverifyInitiateData(jumioNetverifyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateNetVerifyInitiateResponse(ArrayList jumioData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNetVerifyInitiateResponse(jumioData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public int addExperianRequestData(ArrayList expData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addExperianRequestData(expData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateExperianResponseData(ArrayList expData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateExperianResponseData(expData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addExperianResultData(ArrayList experianData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addExperianResultData(experianData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertTUData(ArrayList tuData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertTUData(tuData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTUData(ArrayList tuData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTUData(tuData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertEotpData(ArrayList reqData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertEotpData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateEotpData(ArrayList resData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateEotpData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEOtpDetails(String groupId, String eotpId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getEOtpDetails(groupId,eotpId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGenesysRequestData(ArrayList reqData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addGenesysRequestData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateGenesysResponseData(ArrayList resData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGenesysResponseData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertShuftiProData(ArrayList reqData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertShuftiProData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int updateShuftiProData(ArrayList resData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateShuftiProData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int updateShuftiProDataFromReferenceId(ArrayList resData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateShuftiProDataFromReferenceId(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateShuftiProKYCDetails(ArrayList resData)   throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateShuftiProKYCDetails(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateShuftiProKYCCount(ArrayList resData)   throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateShuftiProKYCCount(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getApiSimulatorResponse(String groupId, String apiName) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getApiSimulatorResponse(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertOrUpdateShuftiProData(ArrayList shuftiProData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertOrUpdateShuftiProData(shuftiProData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRIBRequestData(ArrayList<String> ribData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.addRIBRequestData(ribData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRIBResponseData(ArrayList ribData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRIBResponseData(ribData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCarRequestData(ArrayList reqData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.addCarRequestData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCarResponseData(ArrayList resData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCarResponseData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFIData(ArrayList reqData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertFIData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFIData(ArrayList resData) {  
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFIData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertRIBLoginData(ArrayList reqData) {  
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertRIBLoginData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRIBLoginData(ArrayList resData) { 
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRIBLoginData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertRIBsessionData(ArrayList reqData) { 
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertRIBsessionData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRIBSessionData(ArrayList resData) { 
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRIBSessionData(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertFircoSoftData(ArrayList fercoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertFircoSoftData(fercoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFircoSoftData(ArrayList fercoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFircoSoftData(fercoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGenTicketDtls(ArrayList ticketData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertGenTicketDtls(ticketData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateGenTicketDtls(ArrayList ticketData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGenTicketDtls(ticketData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertCredenceRateData(ArrayList credRateData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCredenceRateData(credRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateCredenceRateData(ArrayList credRateData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCredenceRateData(credRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCredenceDealData(ArrayList credDealData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCredenceDealData(credDealData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCredenceDealData(ArrayList credDealData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCredenceDealData(credDealData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGlobalPayData(ArrayList txnData) throws Throwable {
   		
   		if (dh == null) {
  			doLookUp();
  		}
   		
   		return dh.insertGlobalPayData(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int updateGlobalPayResponse(ArrayList txnData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGlobalPayResponse(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertICoreDedupeData(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertICoreDedupeData(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreDedupeData(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreDedupeData(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCIDisbData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCIDisbData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCIDisbData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCIDisbData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIMPSDisbData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIMPSDisbData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMPSDisbData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateIMPSDisbData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFircoSoftKYCData(ArrayList fircoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertFircoSoftKYCData(fircoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFircoSoftKYCData(ArrayList fircoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFircoSoftKYCData(fircoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCIBalInqData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCIBalInqData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCIBalInqData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCIBalInqData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGlobalPayRefundData(ArrayList globalPayRefundData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertGlobalPayRefundData(globalPayRefundData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateGlobalPayRefundData(ArrayList globalPayRefundData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGlobalPayRefundData(globalPayRefundData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGlobalPayCardData(ArrayList globalPayRefundData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertGlobalPayCardData(globalPayRefundData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateGlobalPayCardData(ArrayList globalPayRefundData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGlobalPayCardData(globalPayRefundData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNetVerifyDeleteResponse(ArrayList jumioData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNetVerifyDeleteResponse(jumioData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateShuftiProDeleteResponse(ArrayList userData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateShuftiProDeleteResponse(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreDateInquiryIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreDateInquiryIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCITransactionData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCITransactionData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCITransactionData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCITransactionData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreDateUpdIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreDateUpdIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFircoTrustCallbackData(ArrayList fercoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFircoTrustCallbackData(fercoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCDCIDisbData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getCDCIDisbData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCIFundTransferStatusInquiry(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCIFundTransferStatusInquiry(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCIFundTransferStatusInquiry(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCIFundTransferStatusInquiry(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIMPSDisbData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getIMPSDisbData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIMPSFundTransferStatusInquiry(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIMPSFundTransferStatusInquiry(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMPSFundTransferStatusInquiry(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateIMPSFundTransferStatusInquiry(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCITxnData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCITxnData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCITxnData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCITxnData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int insertNeftIntegrationDisbData(ArrayList neftData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertNeftIntegrationDisbData(neftData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNeftIntegrationDisbData(ArrayList neftData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNeftIntegrationDisbData(neftData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCIAccTypeData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCIAccTypeData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateCDCIAccTypeData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCIAccTypeData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNeftIntegrationResponseData(ArrayList neftData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNeftIntegrationResponseData(neftData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFircoSoftDeamonData(ArrayList fircoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFircoSoftDeamonData(fircoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRIBLeadData(ArrayList ribLeadData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addRIBLeadData(ribLeadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRIBLeadData(ArrayList ribLeadData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRIBLeadData(ribLeadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRibLeadData(String groupId, String leadId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getRibLeadData(groupId, leadId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRIBInterLeadData(ArrayList ribInterLeadData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.addRIBInterLeadData(ribInterLeadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRIBInterLeadData(ArrayList ribInterLeadData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRIBInterLeadData(ribInterLeadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRibInterLeadData(String groupId, String leadId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getRibInterLeadData(groupId, leadId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRgtnFromNEFT(String groupId,String transRefNo) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getRgtnFromNEFT(groupId, transRefNo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertICoreIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertICoreIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIcoreCIFIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIcoreCIFIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateICoreProfileInquiryIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreProfileInquiryIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreDNCFlagInquiryIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreDNCFlagInquiryIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreKycInquiryIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreKycInquiryIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICorePhoneNumInquiryIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICorePhoneNumInquiryIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateIcoreCIFIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateIcoreCIFIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreDNCFlagUpdIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreDNCFlagUpdIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateICoreCustomerAccountInquiryIntegration(ArrayList iCoreData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateICoreCustomerAccountInquiryIntegration(iCoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCDCIStmntData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCDCIStmntData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCDCIStmntData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCDCIStmntData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String sendToFircoTrust(String groupId,String trn,String preFircoStatus) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.sendToFircoTrust(groupId,trn,preFircoStatus, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertRIBInterLoginReqResData(ArrayList ribData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertRIBInterLoginReqResData(ribData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRIBInterLoginReqResData(ArrayList ribData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRIBInterLoginReqResData(ribData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNameMatchIMPSData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNameMatchIMPSData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNameMatchCDCIData(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNameMatchCDCIData(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIMPSData2(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIMPSData2(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBData(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBData(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBCardRatePullData(ArrayList cardRateData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBCardRatePullData(cardRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBPaymentData(ArrayList paymentData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBPaymentData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBBalanceCheckData(ArrayList paymentData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBBalanceCheckData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBIbanAccountValidation(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBIbanAccountValidation(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBIbanAccountValidation(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBIbanAccountValidation(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBCancelPayment(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBCancelPayment(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBCancelPayment(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBCancelPayment(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBEndPointGuide(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBEndPointGuide(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBEndPointGuide(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBEndPointGuide(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
		public int insertMCBIbanGeneration(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBIbanGeneration(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBIbanGeneration(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBIbanGeneration(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBAccountStatusVerify(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBAccountStatusVerify(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBAccountStatusVerify(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBAccountStatusVerify(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBCardEligibility(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBCardEligibility(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBCardEligibility(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBCardEligibility(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBAPIData(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBAPIData(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBCardRatePullAPIData(ArrayList cardRateData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBCardRatePullAPIData(cardRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBPaymentData(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBPaymentData(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBPaymentTransStatus(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBPaymentTransStatus(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBBalanceCheckData(ArrayList paymentData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBBalanceCheckData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccountInfo(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertAccountInfo(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGmtComplinceCheck(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertGmtComplinceCheck(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	
	public int updateIMPSData2(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateIMPSData2(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccountInfo(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAccountInfo(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateGmtComplinceCheck(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGmtComplinceCheck(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int insertIMPSDisbData2(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIMPSDisbData2(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMPSDisbData2(ArrayList impsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateIMPSDisbData2(impsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEOTPData(String groupId,String otpType)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getEOTPData(groupId,otpType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getGroupCountryWiseMandte(String groupId, String mandateCode)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getGroupCountryWiseMandte(groupId, mandateCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCiffRequestFlag(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getCiffRequestFlag(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getJumioUserCount(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getJumioUserCount(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getShuftiUserCount(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getShuftiUserCount(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int getTUUserCount(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getTUUserCount(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGlobalPayDetail(ArrayList txnData)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getGlobalPayDetail(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCDCIMatchedName(ArrayList cdciData)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getCDCIMatchedName(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertE2FAData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertE2FAData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateE2FAData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateE2FAData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getE2FAData(ArrayList cdciData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getE2FAData(cdciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankCode(ArrayList recvDtsl)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getBankCode(recvDtsl, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSSOData(ArrayList ssoData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertSSOData(ssoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSSOData(ArrayList ssoData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSSOData(ssoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertCRMData(ArrayList crmData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCRMData(crmData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertiblAccountdtls(ArrayList iblAccountDtls) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertiblAccountdtls(iblAccountDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateiblAccountdtls(ArrayList iblAccountDtls) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateiblAccountdtls(iblAccountDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getFIBENEUserCount(String groupId, String userId, String nickName)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getFIBENEUserCount(groupId, userId, nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAxiomData(ArrayList axiomData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertAxiomData(axiomData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAxiomData(ArrayList axiomData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAxiomData(axiomData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertCrnAccDetails(ArrayList apiData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCrnAccDetails(apiData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateCrnAccDetails(ArrayList apiData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCrnAccDetails(apiData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSMSTCPIntegration(ArrayList smsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertSMSTCPIntegration(smsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSMSTCPIntegration(ArrayList smsData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSMSTCPIntegration(smsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkShuftiProData(String groupId, String reference)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.checkShuftiProData(groupId,reference, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getTimzoneDate(String groupId, String countryCode) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getTimzoneDate(groupId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getExperianUserCount(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getExperianUserCount(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCDCIIntData(String groupId, String rgtn,String reqType) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getCDCIIntData(groupId,rgtn,reqType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkShuftiKYCUpdate(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.checkShuftiKYCUpdate(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkShufticallBackDate(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.checkShufticallBackDate(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertAUBankApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertAUBankApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateAUBankApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAUBankApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertWizzApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertWizzApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateWizzApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateWizzApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertHelloPaisaApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertHelloPaisaApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	    }

	    public int updateHelloPaisaApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.updateHelloPaisaApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	    }
	
	public int insertAccessTokenInDB(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertAccessTokenInDB(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getAccessTokenFromDB(String groupId, String apiName) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getAccessTokenFromDB(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addOBPMDTxnDetails(ArrayList xmlParseData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.addOBPMDTxnDetails(xmlParseData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int deleteAccessTokenData(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.deleteAccessTokenData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIcoreCIFAdd(String userId, String groupId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertIcoreCIFAdd(userId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkCiffRequestExist(String groupId, String userId)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.checkCiffRequestExist(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertWTRIntegration(ArrayList wtrData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertWTRIntegration(wtrData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateWTRIntegration(ArrayList wtrData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateWTRIntegration(wtrData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getSSOMasterData(ArrayList ssoData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getSSOMasterData(ssoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertCrossPayDetails(ArrayList intgData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCrossPayDetails(intgData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateCrossPayDetails(ArrayList intgData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCrossPayDetails(intgData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCARIntegrationReqResData(ArrayList carData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertCARIntegrationReqResData(carData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCARIntegrationReqResData(ArrayList carData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateCARIntegrationReqResData(carData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertNTBAUBankApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertNTBAUBankApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateNTBAUBankApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNTBAUBankApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getNTBIntegrationDtls(ArrayList<String> userData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getNTBIntegrationDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRazorpayApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateRazorpayApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertRazorpayApiDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertRazorpayApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertOpenBankingReqResData(ArrayList paymentData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertOpenBankingReqResData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOpenBankingReqResData(ArrayList paymentData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateOpenBankingReqResData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertOpenBankingStatusReqResData(ArrayList paymentData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertOpenBankingStatusReqResData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOpenBankingStatusReqResData(ArrayList paymentData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateOpenBankingStatusReqResData(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertUserMfaDetails(ArrayList apiData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertUserMfaDetails(apiData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateUserMfaDetails(ArrayList apiData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateUserMfaDetails(apiData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String selectUserMfaDetails(ArrayList apiData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.selectUserMfaDetails(apiData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateMfaUserBlockDetails(ArrayList mfaData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMfaUserBlockDetails(mfaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOpenBankingDetail(ArrayList txnData)
	{
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getOpenBankingDetail(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRIBSessionReqResDtls(String groupId, String leadId) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getRIBSessionReqResDtls(groupId, leadId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRIBReqResDtls(String groupId, String leadId) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getRIBReqResDtls(groupId, leadId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertNpciDetails(ArrayList intData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertNpciDetails(intData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateNpciDetails(ArrayList intData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateNpciDetails(intData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getNpciData(ArrayList npciData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getNpciData(npciData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTotalTransactionAmount(ArrayList recvData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getTotalTransactionAmount(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getIntegrationRepostData(String groupId) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getIntegrationRepostData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int insertFircoSoftIndiaKYCData(ArrayList fircoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertFircoSoftIndiaKYCData(fircoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFircoSoftIndiaKYCData(ArrayList fircoData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFircoSoftIndiaKYCData(fircoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int fetchRazorPayPaymentId(ArrayList razorPayReq) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.fetchRazorPayPaymentId(razorPayReq, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertGenesysEncDecReq(ArrayList reqData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertGenesysEncDecReq(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateGenesysEncDecResp(ArrayList resData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateGenesysEncDecResp(resData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSwiftGPITxnDetails(ArrayList insData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertSwiftGPITxnDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftGPITxnDetails(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSwiftGPITxnDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getSwiftGPIRefreshToken(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getSwiftGPIRefreshToken( groupId,  userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public String getUserAccessToken(String groupId, String userId) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserAccessToken(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUserRefreshToken(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserRefreshToken(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderAccessToken(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSenderAccessToken(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSenderAccessToken(ArrayList insData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertSenderAccessToken(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean doesTokenExist(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.doesTokenExist(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String sendToFircoIndia(String groupId,String rgtn) throws Throwable
	{

		if (dh == null) {
			doLookUp();
		}

		return dh.sendToFircoIndia(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int insertBranchLocatorTxnDetails(ArrayList insData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertBranchLocatorTxnDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateBranchLocatorTxnDetails(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateBranchLocatorTxnDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public int insertFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertFlinksAuthorizeApiReqResData(authorizeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFlinksAuthorizeApiReqResData(authorizeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFlinksReqResData(ArrayList sessionDtls) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertFlinksReqResData(sessionDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateFlinksReqResData(ArrayList sessionDtls) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFlinksReqResData(sessionDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateFlinksSessionStatusReqResData(ArrayList<String> tranStatusData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFlinksSessionStatusReqResData(tranStatusData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	
	public int updateFlinksSessionResponse(ArrayList<String> txnData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFlinksSessionResponse(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean ssoTokenExist(String groupId, String userId, String ssoToken) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.ssoTokenExist(groupId,userId,ssoToken, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateStatus(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateStatus(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBRfiDownloadDoc(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBRfiDownloadDoc(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBRfiDownloadDoc(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBRfiDownloadDoc(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBRfiUploadDoc(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBRfiUploadDoc(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBRfiUploadDoc(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBRfiUploadDoc(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBRfiRetrieveRequest(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBRfiRetrieveRequest(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBRfiRetrieveRequest(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBRfiRetrieveRequest(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertMCBRfiUpdateRequest(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertMCBRfiUpdateRequest(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMCBRfiUpdateRequest(ArrayList quoteData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateMCBRfiUpdateRequest(quoteData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int saveVerificationToken(ArrayList userData) throws Throwable {
        if (dh == null) {
            doLookUp();
        }
        return dh.saveVerificationToken(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    

    public ArrayList getLatestTokenByMobile(ArrayList userData) throws Throwable {
        if (dh == null) {
            doLookUp();
        }
        return dh.getLatestTokenByMobile(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }

    public int updateTokenStatus(ArrayList userData) throws Throwable {
        if (dh == null) {
            doLookUp();
        }
        return dh.updateTokenStatus(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    public int updateAttemptCount(ArrayList attemptData) throws Throwable {
        if (dh == null) {
            doLookUp();
        }
        return dh.updateAttemptCount(attemptData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public ArrayList getFlinksSessionData(String groupId, String referenceId) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getFlinksSessionData(groupId,referenceId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
	public int updateFlinksStatusDtlsReqResData(ArrayList<String> tranStatusData) {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateFlinksStatusDtlsReqResData(tranStatusData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "IntegrationsController -- WEB Contoller.";
	}
}
