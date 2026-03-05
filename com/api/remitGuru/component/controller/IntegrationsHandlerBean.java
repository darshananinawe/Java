package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Integrations;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(IntegrationsHandler.class)
public class IntegrationsHandlerBean implements IntegrationsHandler {
	
	private  SessionContext sessionContext = null;

	Integrations integrations = new Integrations();
	
	public int insertIMPSData(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertIMPSData(impsData);
	}
	
	public int updateIMPSData(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateIMPSData(impsData);
	}
	
	public int insertCDCIData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCIData(cdciData);
	}

	public int updateCDCIData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCIData(cdciData);
	}
	
	public int checkJumioNetverifyDataExists(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkJumioNetverifyDataExists(groupId, userId);
	}

	public int insertNetverifyInitiateData(ArrayList jumioNetverifyInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertNetverifyInitiateData(jumioNetverifyInfo);
	}

	public int updateNetVerifyInitiateResponse(ArrayList jumioData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNetVerifyInitiateResponse(jumioData);
	}	
	
	public int addExperianRequestData(ArrayList expData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addExperianRequestData(expData);
	}

	public int updateExperianResponseData(ArrayList expData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateExperianResponseData(expData);
	}
	
	public int addExperianResultData(ArrayList experianData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addExperianResultData(experianData);
	}

	public int insertTUData(ArrayList tuData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertTUData(tuData);
	}

	public int updateTUData(ArrayList tuData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateTUData(tuData);
	}
	
	public int insertEotpData(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertEotpData(reqData);
	}
	
	public int updateEotpData(ArrayList resData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateEotpData(resData);
	}
	
	public ArrayList getEOtpDetails(String groupId, String eotpId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getEOtpDetails(groupId, eotpId);
	}
	
	public int addGenesysRequestData(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addGenesysRequestData(reqData);
	}
	
	public int updateGenesysResponseData(ArrayList resData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGenesysResponseData(resData);
	}
	
	public int insertShuftiProData(ArrayList reqData, Map<String,String> threadAttributes)	{
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertShuftiProData(reqData);
	}

	public int updateShuftiProData(ArrayList resData, Map<String,String> threadAttributes)	{
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateShuftiProData(resData);
	}

	public int updateShuftiProDataFromReferenceId(ArrayList resData, Map<String,String> threadAttributes) 	{
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateShuftiProDataFromReferenceId(resData);
	}
	
	public int updateShuftiProKYCDetails(ArrayList resData, Map<String,String> threadAttributes)   {   
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateShuftiProKYCDetails(resData);
	}
	
	public int updateShuftiProKYCCount(ArrayList resData, Map<String,String> threadAttributes)   {   
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateShuftiProKYCCount(resData);
	}
	
	public String getApiSimulatorResponse(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiSimulatorResponse(groupId, apiName);
	}
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getApiPropDetails(groupId, apiName);
	}
	
	public int insertOrUpdateShuftiProData(ArrayList shuftiProData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertOrUpdateShuftiProData(shuftiProData);
	}
	
	public int addRIBRequestData(ArrayList<String> ribData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addRIBRequestData(ribData);
	}

	public int updateRIBResponseData(ArrayList ribData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRIBResponseData(ribData);
	}
	
	public int addCarRequestData(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addCarRequestData(reqData);
	}
	
	public int updateCarResponseData(ArrayList resData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCarResponseData(resData);
	}
	
	public int insertFIData(ArrayList reqData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertFIData(reqData);
	}
	
	public int updateFIData(ArrayList resData, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFIData(resData);
	}
	
	public int insertRIBLoginData(ArrayList reqData, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertRIBLoginData(reqData);
	}
	
	public int updateRIBLoginData(ArrayList resData, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRIBLoginData(resData);
	}
	
	public int insertRIBsessionData(ArrayList reqData, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertRIBsessionData(reqData);
	}
	
	public int updateRIBSessionData(ArrayList resData, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRIBSessionData(resData);
	}
	
	public int insertFircoSoftData(ArrayList fercoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertFircoSoftData(fercoData);
	}
	
	public int updateFircoSoftData(ArrayList fercoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFircoSoftData(fercoData);
	}
	
	public int insertGenTicketDtls(ArrayList ticketData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertGenTicketDtls(ticketData);
	}
	
	public int updateGenTicketDtls(ArrayList ticketData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGenTicketDtls(ticketData);
	}
	
	public int insertCredenceRateData(ArrayList credRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCredenceRateData(credRateData);
	}
	
	public int updateCredenceRateData(ArrayList credRateData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCredenceRateData(credRateData);
	}
	
	public int insertCredenceDealData(ArrayList credDealData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCredenceDealData(credDealData);
	}
	
	public int updateCredenceDealData(ArrayList credDealData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCredenceDealData(credDealData);
	}
	
	public int insertGlobalPayData(ArrayList txnData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.insertGlobalPayData(txnData);
   	}
	
	public int updateGlobalPayResponse(ArrayList txnData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGlobalPayResponse(txnData);
	}
	
	public int insertICoreDedupeData(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.insertICoreDedupeData(iCoreData);
   	}
	
	public int updateICoreDedupeData(ArrayList iCoreData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateICoreDedupeData(iCoreData);
	}
	
	public int insertCDCIDisbData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCIDisbData(cdciData);
	}

	public int updateCDCIDisbData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCIDisbData(cdciData);
	}
	
	public int insertIMPSDisbData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertIMPSDisbData(cdciData);
	}

	public int updateIMPSDisbData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateIMPSDisbData(cdciData);
	}
	
	public int insertFircoSoftKYCData(ArrayList fircoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertFircoSoftKYCData(fircoData);
	}
	
	public int updateFircoSoftKYCData(ArrayList fircoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFircoSoftKYCData(fircoData);
	}
	
	public int insertCDCIBalInqData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCIBalInqData(cdciData);
	}

	public int updateCDCIBalInqData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCIBalInqData(cdciData);
	}
	
	public int insertGlobalPayRefundData(ArrayList globalPayRefundData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertGlobalPayRefundData(globalPayRefundData);
	}

	public int updateGlobalPayRefundData(ArrayList globalPayRefundData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGlobalPayRefundData(globalPayRefundData);
	}
	
	public int insertGlobalPayCardData(ArrayList txnata, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertGlobalPayCardData(txnata);
	}

	public int updateGlobalPayCardData(ArrayList txnata, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGlobalPayCardData(txnata);
	}
	
	public int updateNetVerifyDeleteResponse(ArrayList jumioData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNetVerifyDeleteResponse(jumioData);
	}
	
	public int updateShuftiProDeleteResponse(ArrayList userData, Map<String,String> threadAttributes) {
		
		return integrations.updateShuftiProDeleteResponse(userData);
	}
	
	public int updateICoreDateInquiryIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateICoreDateInquiryIntegration(iCoreData);
	}
	
	public int insertCDCITransactionData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCITransactionData(cdciData);
	}

	public int updateCDCITransactionData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCITransactionData(cdciData);
	}
	
	public int updateICoreDateUpdIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateICoreDateUpdIntegration(iCoreData);
	}
	
	public int updateFircoTrustCallbackData(ArrayList iCoreData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFircoTrustCallbackData(iCoreData);
	}
	
	
	public ArrayList getCDCIDisbData(ArrayList cdciData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCDCIDisbData(cdciData);
	}

	public int insertCDCIFundTransferStatusInquiry(ArrayList cdciData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCIFundTransferStatusInquiry(cdciData);
	}

	public int updateCDCIFundTransferStatusInquiry(ArrayList cdciData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCIFundTransferStatusInquiry(cdciData);
	}
	
	public ArrayList getIMPSDisbData(ArrayList impsData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getIMPSDisbData(impsData);
	}

	public int insertIMPSFundTransferStatusInquiry(ArrayList impsData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertIMPSFundTransferStatusInquiry(impsData);
	}

	public int updateIMPSFundTransferStatusInquiry(ArrayList impsData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateIMPSFundTransferStatusInquiry(impsData);
	}
	
	public int insertCDCITxnData(ArrayList cdciData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCITxnData(cdciData);
	}

	public int updateCDCITxnData(ArrayList cdciData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCITxnData(cdciData);
	}
	
	public int insertNeftIntegrationDisbData(ArrayList neftData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertNeftIntegrationDisbData(neftData);
	}

	public int updateNeftIntegrationDisbData(ArrayList neftData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNeftIntegrationDisbData(neftData);
	}

	public int insertCDCIAccTypeData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCIAccTypeData(cdciData);
	}
	
	public int updateCDCIAccTypeData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCIAccTypeData(cdciData);
	}	
	
	public int updateNeftIntegrationResponseData(ArrayList neftData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNeftIntegrationResponseData(neftData);
	}

	public int updateFircoSoftDeamonData(ArrayList fircoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFircoSoftDeamonData(fircoData);
	}
	
	public int addRIBLeadData(ArrayList ribLeadData, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addRIBLeadData(ribLeadData);
	}
	
	public int updateRIBLeadData(ArrayList ribLeadData, Map<String, String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRIBLeadData(ribLeadData);
	}
	
	public ArrayList getRibLeadData(String groupId, String leadId, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRibLeadData(groupId, leadId);
	}
	
	public int addRIBInterLeadData(ArrayList ribInterLeadData, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addRIBInterLeadData(ribInterLeadData);
	}

	public int updateRIBInterLeadData(ArrayList ribInterLeadData, Map<String, String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRIBInterLeadData(ribInterLeadData);
	}

	public ArrayList getRibInterLeadData(String groupId, String leadId, Map<String, String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRibInterLeadData(groupId, leadId);
	}
	
	public ArrayList getRgtnFromNEFT(String groupId, String transRefNo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRgtnFromNEFT(groupId, transRefNo);
	}
	
	public int insertICoreIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.insertICoreIntegration(iCoreData);
   	}
	public int insertIcoreCIFIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.insertICoreIntegration(iCoreData);
   	}
	
	public int updateICoreProfileInquiryIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateICoreProfileInquiryIntegration(iCoreData);
	}
	
	public int updateICoreDNCFlagInquiryIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateICoreDNCFlagInquiryIntegration(iCoreData);
	}
	
	public int updateICoreKycInquiryIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateICoreKycInquiryIntegration(iCoreData);
   	}
	
	public int updateICorePhoneNumInquiryIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateICorePhoneNumInquiryIntegration(iCoreData);
   	}
	
	public int updateIcoreCIFIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateIcoreCIFIntegration(iCoreData);
   	}
	
	public int updateICoreDNCFlagUpdIntegration(ArrayList iCoreData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateICoreDNCFlagUpdIntegration(iCoreData);
   	}
	
	public int updateICoreCustomerAccountInquiryIntegration(ArrayList iCoreData,Map<String, String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateICoreCustomerAccountInquiryIntegration(iCoreData);
   	}

	public int insertCDCIStmntData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCDCIStmntData(cdciData);
	}
	
	public int updateCDCIStmntData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCDCIStmntData(cdciData);
	}
	
	public String sendToFircoTrust(String groupId,String trn,String preFircoStatus, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.sendToFircoTrust(groupId,trn,preFircoStatus);
	}
	
	public int insertRIBInterLoginReqResData(ArrayList ribData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertRIBInterLoginReqResData(ribData);
	}
	
	public int updateRIBInterLoginReqResData(ArrayList ribData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRIBInterLoginReqResData(ribData);
	}
	
	public int updateNameMatchIMPSData(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNameMatchIMPSData(impsData);
	}

	public int updateNameMatchCDCIData(ArrayList impsData, Map<String,String> threadAttributes) {
	
	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	return integrations.updateNameMatchCDCIData(impsData);
	}
	
	public int insertIMPSData2(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertIMPSData2(impsData);
	}	
		
	public int insertMCBData(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBData(quoteData);
	}
	
	public int insertMCBCardRatePullData(ArrayList cardRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBCardRatePullData(cardRateData);
	}
	
	public int insertMCBPaymentData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBPaymentData(paymentData);
	}
	
	public int insertMCBBalanceCheckData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBBalanceCheckData(paymentData);
	}
	
	public int insertMCBIbanAccountValidation(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBIbanAccountValidation(paymentData);
	}
	
	public int updateMCBIbanAccountValidation(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBIbanAccountValidation(quoteData);
	}
	
	public int insertMCBCancelPayment(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBCancelPayment(paymentData);
	}
	
	public int updateMCBCancelPayment(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBCancelPayment(quoteData);
	}
	
    public int insertMCBEndPointGuide(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBEndPointGuide(paymentData);
	}
	
	public int updateMCBEndPointGuide(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBEndPointGuide(quoteData);
	}
	
	public int insertMCBIbanGeneration(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBIbanGeneration(paymentData);
	}
	
	public int updateMCBIbanGeneration(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBIbanGeneration(quoteData);
	}
	
    public int insertMCBAccountStatusVerify(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBAccountStatusVerify(paymentData);
	}
	
	public int updateMCBAccountStatusVerify(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBAccountStatusVerify(quoteData);
	}
	
	public int insertMCBCardEligibility(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBCardEligibility(paymentData);
	}
	
	public int updateMCBCardEligibility(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBCardEligibility(quoteData);
	}
	
	public int updateMCBAPIData(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBAPIData(quoteData);
	}
	
	public int updateMCBCardRatePullAPIData(ArrayList cardRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBCardRatePullAPIData(cardRateData);
	}
	
	public int updateMCBPaymentData(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBPaymentData(quoteData);
	}
	
	public int updateMCBPaymentTransStatus(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBPaymentTransStatus(quoteData);
	}
	
	public int updateMCBBalanceCheckData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBBalanceCheckData(paymentData);
	}
	
	
	public int insertAccountInfo(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccountInfo(impsData);
	}
	
	public int insertGmtComplinceCheck(ArrayList impsData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return integrations.insertGmtComplinceCheck(impsData);
	}
	
	public int updateIMPSData2(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateIMPSData2(impsData);
	}
	
	public int updateAccountInfo(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccountInfo(impsData);
	}
	
	public int updateGmtComplinceCheck(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGmtComplinceCheck(impsData);
	}
	
	
	public int insertIMPSDisbData2(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertIMPSDisbData2(impsData);
	}

	public int updateIMPSDisbData2(ArrayList impsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateIMPSDisbData2(impsData);
	}
	
	public ArrayList getEOTPData(String groupId, String otpType, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getEOTPData(groupId, otpType);
	}
	
	public String getGroupCountryWiseMandte(String groupId, String mandateCode, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getGroupCountryWiseMandte(groupId, mandateCode);
	}
	
	public ArrayList getCiffRequestFlag(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCiffRequestFlag(groupId, userId);
	}

	public int getJumioUserCount(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getJumioUserCount(groupId, userId);
	}

	public int getShuftiUserCount(String groupId, String userId, Map<String,String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getShuftiUserCount(groupId, userId);
	}
	
	public int getTUUserCount(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getTUUserCount(groupId, userId);
	}
	
	public ArrayList getGlobalPayDetail(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getGlobalPayDetail(txnData);
	}
	
	public ArrayList getCDCIMatchedName(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCDCIMatchedName(cdciData);
	}
	
	public int insertE2FAData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertE2FAData(cdciData);
	}

	public int updateE2FAData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateE2FAData(cdciData);
	}
	
	public ArrayList getE2FAData(ArrayList cdciData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getE2FAData(cdciData);
	}
	
	public ArrayList getBankCode(ArrayList recvDtsl, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getBankCode(recvDtsl);
	}

	public int insertSSOData(ArrayList ssoData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertSSOData(ssoData);
	}

	public int updateSSOData(ArrayList ssoData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateSSOData(ssoData);
	}
	
	public int insertCRMData(ArrayList crmData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCRMData(crmData);
	}
	
	public int insertiblAccountdtls(ArrayList iblAccountDtls, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertiblAccountdtls(iblAccountDtls);
	}

	public int updateiblAccountdtls(ArrayList iblAccountDtls, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateiblAccountdtls(iblAccountDtls);
	}
	
	public int getFIBENEUserCount(String groupId, String userId, String nickName,Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getFIBENEUserCount(groupId, userId, nickName);
	}
	
	public int insertAxiomData(ArrayList axiomData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAxiomData(axiomData);
	}

	public int updateAxiomData(ArrayList axiomData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAxiomData(axiomData);
	}
	
	public int insertCrnAccDetails(ArrayList apiData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCrnAccDetails(apiData);
	}
	public int updateCrnAccDetails(ArrayList apiData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCrnAccDetails(apiData);
	}
	
	public int insertSMSTCPIntegration(ArrayList smsData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertSMSTCPIntegration(smsData);
	}
	
	public int updateSMSTCPIntegration(ArrayList smsData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateSMSTCPIntegration(smsData);
	}
	
	public ArrayList checkShuftiProData(String groupId, String reference, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkShuftiProData(groupId, reference);
	}
	
	public String getTimzoneDate(String groupId, String countryCode, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getTimzoneDate(groupId, countryCode);
	}
	
	public int getExperianUserCount(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getExperianUserCount(groupId, userId);
	}
	
	public ArrayList getCDCIIntData(String groupId, String rgtn, String reqType, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCDCIIntData(groupId, rgtn, reqType);
	}
		
	public ArrayList checkShuftiKYCUpdate(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkShuftiKYCUpdate(groupId, userId);
	}
	
	public ArrayList checkShufticallBackDate(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkShufticallBackDate(groupId, userId);
	}

	public int insertAUBankApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAUBankApiDetails(insData);
	}

	public int updateAUBankApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAUBankApiDetails(insData);
	}
	
	public int insertWizzApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertWizzApiDetails(insData);
	}

	public int updateWizzApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateWizzApiDetails(insData);
	}
	
	public int insertHelloPaisaApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertHelloPaisaApiDetails(insData);
	}

	public int updateHelloPaisaApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateHelloPaisaApiDetails(insData);
	}
	
	public int insertAccessTokenInDB(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAccessTokenInDB(insData);
	}

	public String getAccessTokenFromDB(String groupId, String apiName, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getAccessTokenFromDB(groupId, apiName);
	}

	public int addOBPMDTxnDetails(ArrayList xmlParseData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.addOBPMDTxnDetails(xmlParseData);
	}

	public int deleteAccessTokenData(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.deleteAccessTokenData(insData);
	}
	
	public int insertIcoreCIFAdd(String userId, String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertIcoreCIFAdd(userId,groupId);
	}
	
	public ArrayList checkCiffRequestExist(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkCiffRequestExist(groupId, userId);
	}
	
	public int insertWTRIntegration(ArrayList wtrData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.insertWTRIntegration(wtrData);
   	}
	
	public int updateWTRIntegration(ArrayList wtrData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateWTRIntegration(wtrData);
   	}
	
	public ArrayList getSSOMasterData(ArrayList ssoData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.getSSOMasterData(ssoData);
	}

	public int insertCrossPayDetails(ArrayList intgData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.insertCrossPayDetails(intgData);
	}

	public int updateCrossPayDetails(ArrayList intgData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return integrations.updateCrossPayDetails(intgData);
	}	
	
	public int insertCARIntegrationReqResData(ArrayList carData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertCARInterationReqResData(carData);
	}

	public int updateCARIntegrationReqResData(ArrayList carData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateCARIntegrationReqResData(carData);
	}

	public int insertNTBAUBankApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertNTBAUBankApiDetails(insData);
	}

	public int updateNTBAUBankApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNTBAUBankApiDetails(insData);
	}

	public ArrayList getNTBIntegrationDtls(ArrayList<String> userData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getNTBIntegrationDtls(userData);
	}

	public int updateRazorpayApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateRazorpayApiDetails(insData);
	}

	public int insertRazorpayApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertRazorpayApiDetails(insData);
	}
	
	public int insertOpenBankingReqResData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertOpenBankingReqResData(paymentData);
	}
	
	public int updateOpenBankingReqResData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateOpenBankingReqResData(paymentData);
	}
	
	public int insertOpenBankingStatusReqResData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertOpenBankingStatusReqResData(paymentData);
	}
	
	public int updateOpenBankingStatusReqResData(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateOpenBankingStatusReqResData(paymentData);
	}

	public int insertUserMfaDetails(ArrayList apiData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertUserMfaDetails(apiData);
	}

	public int updateUserMfaDetails(ArrayList apiData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateUserMfaDetails(apiData);
	}

	public String selectUserMfaDetails(ArrayList apiData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.selectUserMfaDetails(apiData);
	}

	public int updateMfaUserBlockDetails(ArrayList mfaData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMfaUserBlockDetails(mfaData);
	}
	
	public ArrayList getOpenBankingDetail(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getOpenBankingDetail(txnData);
	}
	
	public ArrayList getRIBSessionReqResDtls(String groupId, String leadId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRIBSessionReqResDtls(groupId, leadId);
	}
	
	public ArrayList getRIBReqResDtls(String groupId, String leadId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getRIBReqResDtls(groupId, leadId);
	}

	public int insertNpciDetails(ArrayList intData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertNpciDetails(intData);
	}

	public int updateNpciDetails(ArrayList intData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateNpciDetails(intData);
	}

	public ArrayList getNpciData(ArrayList npciData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getNpciData(npciData);
	}
	
	public ArrayList getTotalTransactionAmount(ArrayList recvData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getTotalTransactionAmount(recvData);
	}

	public ArrayList getIntegrationRepostData(String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getIntegrationRepostData(groupId);
	}
	
	public int insertFircoSoftIndiaKYCData(ArrayList fircoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertFircoSoftIndiaKYCData(fircoData);
	}
	
	public int updateFircoSoftIndiaKYCData(ArrayList fircoData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFircoSoftIndiaKYCData(fircoData);
	}
	
	public int fetchRazorPayPaymentId(ArrayList razorPayReq, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.fetchRazorPayPaymentId(razorPayReq);
	}
	
	public int insertGenesysEncDecReq(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertGenesysEncDecReq(reqData);
	}
	
	public int updateGenesysEncDecResp(ArrayList resData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateGenesysEncDecResp(resData);
	}
	
	public String getSwiftGPIRefreshToken(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getSwiftGPIRefreshToken(groupId,userId);
	} 
	
	public int insertSwiftGPITxnDetails(ArrayList insData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertSwiftGPITxnDetails(insData);
	}
	
	public int updateSwiftGPITxnDetails(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateSwiftGPITxnDetails(updData);
	} 
	
	public String getUserAccessToken(String groupId, String userId, Map<String,String> threadAttributes)
   {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getUserAccessToken(groupId,userId);
   }
	
	public String getUserRefreshToken(String groupId, String userId, Map<String,String> threadAttributes)
   {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getUserRefreshToken(groupId,userId);
   }
	
	public int updateSenderAccessToken(ArrayList resData, Map<String,String> threadAttributes)   {   
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateSenderAccessToken(resData);
	}
	
	public int insertSenderAccessToken(ArrayList insData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertSenderAccessToken(insData);
	}
	
	public boolean doesTokenExist(String groupId, String userId, Map<String,String> threadAttributes)   {   
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.doesTokenExist(groupId,userId);
	}
	
	public String sendToFircoIndia(String groupId,String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.sendToFircoIndia(groupId,rgtn);
	}
	
	public int insertBranchLocatorTxnDetails(ArrayList insData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertBranchLocatorTxnDetails(insData);
	}
	
	
	public int updateBranchLocatorTxnDetails(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateBranchLocatorTxnDetails(updData);
	}
	
	public int insertFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertFlinksAuthorizeApiReqResData(authorizeData);
	}

	public int updateFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFlinksAuthorizeApiReqResData(authorizeData);
	}
	
	public int insertFlinksReqResData(ArrayList sessionDtls, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertFlinksReqResData(sessionDtls);
	}
	
	public int updateFlinksReqResData(ArrayList sessionDtls, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFlinksReqResData(sessionDtls);
	}

	public int updateFlinksSessionStatusReqResData(ArrayList<String> tranStatusData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFlinksSessionStatusReqResData(tranStatusData);
	}
	
	public int updateFlinksSessionResponse(ArrayList<String> txnData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateFlinksSessionResponse(txnData);
	}
	
	public boolean ssoTokenExist(String groupId, String userId,  String ssoToken, Map<String,String> threadAttributes)   {   
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.ssoTokenExist(groupId,userId,ssoToken);
	}

	public int updateStatus(String groupId, String userId,Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);	
		return integrations.updateStatus(groupId, userId);
	}
	
	public int insertMCBRfiDownloadDoc(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBRfiDownloadDoc(paymentData);
	}
	
	public int updateMCBRfiDownloadDoc(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBRfiDownloadDoc(quoteData);
	}
	
	public int insertMCBRfiUploadDoc(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBRfiUploadDoc(paymentData);
	}
	
	public int updateMCBRfiUploadDoc(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBRfiUploadDoc(quoteData);
	}
	
	public int insertMCBRfiRetrieveRequest(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBRfiRetrieveRequest(paymentData);
	}
	
	public int updateMCBRfiRetrieveRequest(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBRfiRetrieveRequest(quoteData);
	}
	
	public int insertMCBRfiUpdateRequest(ArrayList paymentData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertMCBRfiUpdateRequest(paymentData);
	}
	
	public int updateMCBRfiUpdateRequest(ArrayList quoteData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateMCBRfiUpdateRequest(quoteData);
	}
	
	public int saveVerificationToken(ArrayList userData, Map<String, String> requestThreadAttributes) {
		
	    new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
	    return integrations.saveVerificationToken(userData);	    
	}

		

	public ArrayList getLatestTokenByMobile(ArrayList userData, Map<String, String> requestThreadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
		return integrations.getLatestTokenByMobile(userData);
	
	}   
	  
	public int updateTokenStatus(ArrayList userData, Map<String, String> requestThreadAttributes) {
	        new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
	        return integrations.updateTokenStatus(userData);
	}
	public int updateAttemptCount(ArrayList attemptData, Map<String, String> requestThreadAttributes) {
        new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
        return integrations.updateAttemptCount(attemptData);
	}
	
	public ArrayList getFlinksSessionData(String groupId,String referenceId, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getFlinksSessionData(groupId,referenceId);
	}
	
	public int updateFlinksStatusDtlsReqResData(ArrayList<String> tranStatusData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return integrations.updateFlinksStatusDtlsReqResData(tranStatusData);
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

	        return "IntegerationsHandlerBean -- Stateless Session Bean.";
	    }

		
}
