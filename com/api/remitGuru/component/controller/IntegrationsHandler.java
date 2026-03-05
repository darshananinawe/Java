package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public interface IntegrationsHandler {
	
	public int insertIMPSData(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateIMPSData(ArrayList impsData, Map<String, String> requestThreadAttributes);

	public int insertCDCIData(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int updateCDCIData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int checkJumioNetverifyDataExists(String groupId, String userId, Map<String, String> requestThreadAttributes);

	public int insertNetverifyInitiateData(ArrayList jumioNetverifyInfo, Map<String, String> requestThreadAttributes);

	public int updateNetVerifyInitiateResponse(ArrayList jumioData, Map<String, String> requestThreadAttributes);
	
	public int addExperianRequestData(ArrayList expData, Map<String, String> requestThreadAttributes);

	public int updateExperianResponseData(ArrayList expData, Map<String, String> requestThreadAttributes);
	
	public int addExperianResultData(ArrayList experianData, Map<String, String> requestThreadAttributes);

	public int insertTUData(ArrayList tuData, Map<String, String> requestThreadAttributes);

	public int updateTUData(ArrayList tuData, Map<String, String> requestThreadAttributes);

	public int insertEotpData(ArrayList reqData, Map<String, String> requestThreadAttributes);

	public int updateEotpData(ArrayList resData, Map<String, String> requestThreadAttributes);

	public ArrayList getEOtpDetails(String groupId, String eotpId, Map<String, String> requestThreadAttributes);
	
	public int addGenesysRequestData(ArrayList reqData, Map<String, String> requestThreadAttributes);
	
	public int updateGenesysResponseData(ArrayList resData, Map<String, String> requestThreadAttributes);

	public int insertShuftiProData(ArrayList reqData, Map<String, String> requestThreadAttributes);

	public int updateShuftiProData(ArrayList resData, Map<String, String> requestThreadAttributes);

	public int updateShuftiProDataFromReferenceId(ArrayList resData, Map<String, String> requestThreadAttributes);

	public int updateShuftiProKYCDetails(ArrayList resData, Map<String, String> requestThreadAttributes);
	
	public int updateShuftiProKYCCount(ArrayList resData, Map<String, String> requestThreadAttributes);
	
	public String getApiSimulatorResponse(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertOrUpdateShuftiProData(ArrayList shuftiProData, Map<String, String> requestThreadAttributes);
	
	public int addRIBRequestData(ArrayList<String> ribData, Map<String, String> requestThreadAttributes);

	public int updateRIBResponseData(ArrayList ribData, Map<String, String> requestThreadAttributes);
	
	public int addCarRequestData(ArrayList reqData, Map<String, String> requestThreadAttributes);
	
	public int updateCarResponseData(ArrayList resData, Map<String, String> requestThreadAttributes);

	public int insertFIData(ArrayList reqData, Map<String, String> requestThreadAttributes);

	public int updateFIData(ArrayList resData, Map<String, String> requestThreadAttributes);

	public int insertRIBLoginData(ArrayList reqData, Map<String, String> requestThreadAttributes);
	
	public int updateRIBLoginData(ArrayList resData, Map<String, String> requestThreadAttributes); 
	
	public int insertRIBsessionData(ArrayList reqData, Map<String, String> requestThreadAttributes);
	
	public int updateRIBSessionData(ArrayList resData, Map<String, String> requestThreadAttributes);
	
	public int insertFircoSoftData(ArrayList fercoData, Map<String, String> requestThreadAttributes);
	
	public int updateFircoSoftData(ArrayList fercoData, Map<String, String> requestThreadAttributes);

	public int insertGenTicketDtls(ArrayList ticketData, Map<String, String> requestThreadAttributes);

	public int updateGenTicketDtls(ArrayList ticketData, Map<String, String> requestThreadAttributes);

	public int insertCredenceRateData(ArrayList credRateData, Map<String, String> requestThreadAttributes);

	public int updateCredenceRateData(ArrayList credRateData, Map<String, String> requestThreadAttributes);
	
	public int insertCredenceDealData(ArrayList credDealData, Map<String, String> requestThreadAttributes);
	
	public int updateCredenceDealData(ArrayList credDealData, Map<String, String> requestThreadAttributes);
	
	public int insertGlobalPayData(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateGlobalPayResponse(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int insertICoreDedupeData(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateICoreDedupeData(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCIDisbData(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int updateCDCIDisbData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int insertIMPSDisbData(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateIMPSDisbData(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertFircoSoftKYCData(ArrayList fircoData, Map<String, String> requestThreadAttributes);
	
	public int updateFircoSoftKYCData(ArrayList fircoData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCIBalInqData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int updateCDCIBalInqData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int insertGlobalPayRefundData(ArrayList globalPayRefundData, Map<String, String> requestThreadAttributes);
	
	public int updateGlobalPayRefundData(ArrayList globalPayRefundData, Map<String, String> requestThreadAttributes);
	
	public int insertGlobalPayCardData(ArrayList globalPayRefundData, Map<String, String> requestThreadAttributes);
	
	public int updateGlobalPayCardData(ArrayList globalPayRefundData, Map<String, String> requestThreadAttributes);
	
	public int updateNetVerifyDeleteResponse(ArrayList jumioData, Map<String, String> requestThreadAttributes);
	
	public int updateShuftiProDeleteResponse(ArrayList userData, Map<String, String> requestThreadAttributes);
	
	public int updateICoreDateInquiryIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCITransactionData(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int updateCDCITransactionData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int updateICoreDateUpdIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateFircoTrustCallbackData(ArrayList fircoData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getCDCIDisbData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCIFundTransferStatusInquiry(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int updateCDCIFundTransferStatusInquiry(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getIMPSDisbData(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertIMPSFundTransferStatusInquiry(ArrayList impsData, Map<String, String> requestThreadAttributes);

	public int updateIMPSFundTransferStatusInquiry(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCITxnData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int updateCDCITxnData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int insertNeftIntegrationDisbData(ArrayList neftData, Map<String, String> requestThreadAttributes);

	public int updateNeftIntegrationDisbData(ArrayList neftData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCIAccTypeData(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int updateCDCIAccTypeData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int updateNeftIntegrationResponseData(ArrayList neftData, Map<String, String> requestThreadAttributes);

	public int updateFircoSoftDeamonData(ArrayList fircoData, Map<String, String> requestThreadAttributes);

	public int addRIBLeadData(ArrayList ribLeadData, Map<String, String> requestThreadAttributes);

	public int updateRIBLeadData(ArrayList ribLeadData, Map<String, String> requestThreadAttributes);

	public ArrayList getRibLeadData(String groupId, String leadId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getRgtnFromNEFT(String groupId, String transRefNo, Map<String, String> requestThreadAttributes);
	
	public int insertICoreIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int insertIcoreCIFIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateICoreProfileInquiryIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateICoreDNCFlagInquiryIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes); 
		
	public int updateICoreKycInquiryIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateICorePhoneNumInquiryIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateIcoreCIFIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int updateICoreDNCFlagUpdIntegration(ArrayList iCoreData, Map<String, String> requestThreadAttributes);
	
	public int insertCDCIStmntData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int updateCDCIStmntData(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int addRIBInterLeadData(ArrayList ribInterLeadData, Map<String, String> requestThreadAttributes);

	public int updateRIBInterLeadData(ArrayList ribInterLeadData, Map<String, String> requestThreadAttributes);

	public ArrayList getRibInterLeadData(String groupId, String leadId, Map<String, String> requestThreadAttributes);
	
	public String sendToFircoTrust(String groupId,String trn,String preFircoStatus, Map<String, String> requestThreadAttributes);

	public int updateICoreCustomerAccountInquiryIntegration(ArrayList iCoreData,Map<String, String> requestThreadAttributes);
	
	public int insertRIBInterLoginReqResData(ArrayList ribData, Map<String, String> requestThreadAttributes);

	public int updateRIBInterLoginReqResData(ArrayList ribData, Map<String, String> requestThreadAttributes);
	
	public int updateNameMatchIMPSData(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateNameMatchCDCIData(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertIMPSData2(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBData(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBCardRatePullData(ArrayList cardRateData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBPaymentData(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBBalanceCheckData(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBIbanAccountValidation(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBIbanAccountValidation(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
    public int insertMCBCancelPayment(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBCancelPayment(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
    public int insertMCBEndPointGuide(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBEndPointGuide(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBIbanGeneration(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBIbanGeneration(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
    public int insertMCBAccountStatusVerify(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBAccountStatusVerify(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBCardEligibility(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBCardEligibility(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBAPIData(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBCardRatePullAPIData(ArrayList cardRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBPaymentData(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBPaymentTransStatus(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBBalanceCheckData(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int insertAccountInfo(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertGmtComplinceCheck(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateIMPSData2(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateAccountInfo(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateGmtComplinceCheck(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int insertIMPSDisbData2(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public int updateIMPSDisbData2(ArrayList impsData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getEOTPData(String groupId, String otpType, Map<String, String> requestThreadAttributes);
	
	public String getGroupCountryWiseMandte(String groupId, String mandateCode, Map<String, String> requestThreadAttributes);
	
	public ArrayList getCiffRequestFlag(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public int getJumioUserCount(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public int getShuftiUserCount(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public int getTUUserCount(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getGlobalPayDetail(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getCDCIMatchedName(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public int insertE2FAData(ArrayList cdciData, Map<String, String> requestThreadAttributes);

	public int updateE2FAData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getE2FAData(ArrayList cdciData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getBankCode(ArrayList recvDtsl, Map<String,String> threadAttributes);

	public int insertSSOData(ArrayList ssoData, Map<String, String> threadRequestAttributesAsMap);

	public int updateSSOData(ArrayList ssoData, Map<String, String> threadRequestAttributesAsMap);

	public int insertCRMData(ArrayList crmData, Map<String, String> threadRequestAttributesAsMap);
	
	public int insertiblAccountdtls(ArrayList iblAccountDtls, Map<String, String> threadRequestAttributesAsMap);

	public int updateiblAccountdtls(ArrayList iblAccountDtls, Map<String, String> threadRequestAttributesAsMap);
	
	public int getFIBENEUserCount(String groupId, String userId, String nickName, Map<String, String> requestThreadAttributes);

	public int insertAxiomData(ArrayList axiomData, Map<String, String> requestThreadAttributes);

	public int updateAxiomData(ArrayList axiomData, Map<String, String> requestThreadAttributes);

	public int insertCrnAccDetails(ArrayList apiData, Map<String, String> threadRequestAttributesAsMap);

	public int updateCrnAccDetails(ArrayList apiData, Map<String, String> threadRequestAttributesAsMap);	
	
	public int insertSMSTCPIntegration(ArrayList smsData, Map<String, String> threadRequestAttributesAsMap);	
	
	public int updateSMSTCPIntegration(ArrayList smsData, Map<String, String> threadRequestAttributesAsMap);	
	
	public ArrayList checkShuftiProData(String groupId, String reference, Map<String, String> threadRequestAttributesAsMap);	
	
	public String getTimzoneDate(String groupId, String countryCode, Map<String, String> threadRequestAttributesAsMap);	
	
	public int getExperianUserCount(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getCDCIIntData(String groupId, String rgtn, String reqType, Map<String, String> requestThreadAttributes);
	
	public ArrayList checkShuftiKYCUpdate(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public ArrayList checkShufticallBackDate(String groupId, String userId, Map<String, String> requestThreadAttributes);

	public int insertAUBankApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateAUBankApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertHelloPaisaApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

    public int updateHelloPaisaApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertAccessTokenInDB(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public String getAccessTokenFromDB(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int addOBPMDTxnDetails(ArrayList xmlParseData, Map<String, String> requestThreadAttributes);

	public int deleteAccessTokenData(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertIcoreCIFAdd(String userId, String groupId, Map<String, String> requestThreadAttributes);
	
	public ArrayList checkCiffRequestExist(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public int insertWTRIntegration(ArrayList wtrData, Map<String, String> requestThreadAttributes);
	
	public int updateWTRIntegration(ArrayList wtrData, Map<String, String> requestThreadAttributes);

	public ArrayList getSSOMasterData(ArrayList ssoData, Map<String, String> requestThreadAttributes);
	
	public int insertCrossPayDetails(ArrayList intgData, Map<String, String> requestThreadAttributes);

	public int updateCrossPayDetails(ArrayList intgData, Map<String, String> requestThreadAttributes);
	
	public int insertCARIntegrationReqResData(ArrayList carData, Map<String, String> requestThreadAttributes);

	public int updateCARIntegrationReqResData(ArrayList carData, Map<String, String> requestThreadAttributes);

	public int insertNTBAUBankApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateNTBAUBankApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public ArrayList getNTBIntegrationDtls(ArrayList<String> userData, Map<String, String> requestThreadAttributes);

	public int updateRazorpayApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int insertRazorpayApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);	
	
	public int insertOpenBankingReqResData(ArrayList paymentData, Map<String, String> requestThreadAttributes);

	public int updateOpenBankingReqResData(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int insertOpenBankingStatusReqResData(ArrayList paymentData, Map<String, String> requestThreadAttributes);

	public int updateOpenBankingStatusReqResData(ArrayList paymentData, Map<String, String> requestThreadAttributes);

	public int insertUserMfaDetails(ArrayList apiData, Map<String, String> requestThreadAttributes);

	public int updateUserMfaDetails(ArrayList apiData, Map<String, String> requestThreadAttributes);

	public String selectUserMfaDetails(ArrayList apiData, Map<String, String> requestThreadAttributes);

	public int updateMfaUserBlockDetails(ArrayList mfaData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getOpenBankingDetail(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getRIBSessionReqResDtls(String groupId, String leadId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getRIBReqResDtls(String groupId, String leadId, Map<String, String> requestThreadAttributes);

	public int insertNpciDetails(ArrayList intData, Map<String, String> requestThreadAttributes);

	public int updateNpciDetails(ArrayList intData, Map<String, String> requestThreadAttributes);

	public ArrayList getNpciData(ArrayList npciData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getTotalTransactionAmount(ArrayList recvData, Map<String, String> requestThreadAttributes);

	public ArrayList getIntegrationRepostData(String groupId, Map<String, String> requestThreadAttributes);
	
	public int insertFircoSoftIndiaKYCData(ArrayList fircoData, Map<String, String> requestThreadAttributes);
	
	public int updateFircoSoftIndiaKYCData(ArrayList fircoData, Map<String, String> requestThreadAttributes);

	public int fetchRazorPayPaymentId(ArrayList razorPayReq, Map<String, String> threadRequestAttributesAsMap);

	public int insertGenesysEncDecReq(ArrayList reqData, Map<String, String> threadRequestAttributesAsMap);

	public int updateGenesysEncDecResp(ArrayList resData, Map<String, String> threadRequestAttributesAsMap);
	
	public int insertSwiftGPITxnDetails(ArrayList insData, Map<String, String> requestThreadAttributes);
	
	public int updateSwiftGPITxnDetails(ArrayList insData, Map<String, String> requestThreadAttributes);

	public String getUserAccessToken(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);

	public String getUserRefreshToken(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);

	public String getSwiftGPIRefreshToken(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);

	public int updateSenderAccessToken(ArrayList updData, Map<String, String> threadRequestAttributesAsMap);
	
	public int insertSenderAccessToken(ArrayList insData, Map<String, String> requestThreadAttributes);
	
	public boolean doesTokenExist(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);
	
	public String sendToFircoIndia(String groupId,String rgtn, Map<String, String> requestThreadAttributes);

	public int insertBranchLocatorTxnDetails(ArrayList insData, Map<String, String> threadRequestAttributesAsMap);

	public int updateBranchLocatorTxnDetails(ArrayList updData, Map<String, String> threadRequestAttributesAsMap);

	public int insertFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData,Map<String, String> threadRequestAttributesAsMap);

	public int updateFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData,Map<String, String> threadRequestAttributesAsMap);
	
	public int insertFlinksReqResData(ArrayList sessionDtls, Map<String, String> requestThreadAttributes);

	public int updateFlinksReqResData(ArrayList sessionDtls, Map<String, String> requestThreadAttributes);
	
	public int updateFlinksSessionStatusReqResData(ArrayList<String> tranStatusData,Map<String, String> threadRequestAttributesAsMap);

	public int updateFlinksSessionResponse(ArrayList<String> txnData, Map<String, String> threadRequestAttributesAsMap);

	public boolean ssoTokenExist(String groupId, String userId, String ssoToken, Map<String, String> requestThreadAttributes);
	
	public int updateStatus(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);
	
	public int insertMCBRfiDownloadDoc(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBRfiDownloadDoc(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBRfiUploadDoc(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBRfiUploadDoc(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBRfiRetrieveRequest(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBRfiRetrieveRequest(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int insertMCBRfiUpdateRequest(ArrayList paymentData, Map<String, String> requestThreadAttributes);
	
	public int updateMCBRfiUpdateRequest(ArrayList quoteData, Map<String, String> requestThreadAttributes);
	
	public int saveVerificationToken(ArrayList userData, Map<String, String> requestThreadAttributes);


	public ArrayList getLatestTokenByMobile(ArrayList userData, Map<String, String> requestThreadAttributes);

	public int updateTokenStatus(ArrayList userData, Map<String, String> requestThreadAttributes);
	
	public int updateAttemptCount(ArrayList attemptData, Map<String, String> requestThreadAttributes);
	public ArrayList getFlinksSessionData(String groupId,String referenceId, Map<String, String> requestThreadAttributes);
	
	public int updateFlinksStatusDtlsReqResData(ArrayList<String> tranStatusData,Map<String, String> threadRequestAttributesAsMap);
	
}
