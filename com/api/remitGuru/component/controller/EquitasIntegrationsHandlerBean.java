package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.Remote;

import com.api.remitGuru.component.domain.EquitasIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(EquitasIntegrationsHandler.class)
public class EquitasIntegrationsHandlerBean implements EquitasIntegrationsHandler {
	
	private  SessionContext sessionContext = null;

	EquitasIntegrations integrations = new EquitasIntegrations();
	
	public int updateEquitasApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateEquitasApiDetails(insData);
	}
	
	public int updateEquitasCustDetails(ArrayList<String> custReqData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateEquitasCustDetails(custReqData);
	}
	
	public int updateEquitasStatusApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateEquitasStatusApiDetails(insData);
	}
	
	public int updateTxnCloseStatus(ArrayList<String> updData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateTxnCloseStatus(updData);
	}
	
	public int updateTxnCompleteStatus(ArrayList<String> updData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateTxnCompleteStatus(updData);
	}
	
	public int insertEquitasApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertEquitasApiDetails(insData);
	}
	
	public int insertEquitasStatusApiDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertEquitasStatusApiDetails(insData);
	}
	
	public int deleteAccessTokenData(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.deleteAccessTokenData(insData);
	}
	
	
	public int updateAvgMonthlyBalanceData(ArrayList customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAvgMonthlyBalanceData(customerData);
	}
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getTransactionDtl(groupId,loginId,rgtn);
	}
	public ArrayList getMakerCheckerRecord(String groupId, String custId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getMakerCheckerRecord(groupId,custId,rgtn);
	}
	
	public ArrayList getDealTransactionDetails(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getDealTransactionDetails(customerData);
	}
	
	public ArrayList getMarketingHoursTime(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getMarketingHoursTime(customerData);
	}
	
	public int insertDealId(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertDealId(insData);
	}
	
	
	public ArrayList getDealStatusRecord(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getDealStatusRecord(customerData);
	}
	
	public int updateDealStatusRecord(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateDealStatusRecord(insData);
	}
	
	public ArrayList checkEquitasCustomerRegistration(ArrayList<String> selData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.checkEquitasCustomerRegistration(selData);
	}
	
	public ArrayList getDealCreationTimeStamp(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getDealCreationTimeStamp(customerData);
	}
	
	public int insertHoldMarkingData(ArrayList<String> insData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertHoldMarkingData(insData);
	}
	
	public ArrayList getHoldMarkingData(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getHoldMarkingData(customerData);
	}	
	
	public ArrayList getCustomerFetchStatus(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCustomerFetchStatus(customerData);
	}
	public ArrayList getStatusRecordHoldAML(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getStatusRecordHoldAML(customerData);
	}
	
	public ArrayList getAmlDetailsByRgtn(ArrayList<String> amlSearchData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getAmlDetailsByRgtn(amlSearchData);
	}
	
	public int insertAmlDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertAmlDetails(insData);
	}
	
	public int updateAlmStatusDetails(ArrayList<String> updData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAlmStatusDetails(updData);
	}
	public int updateAlmDetails(ArrayList<String> updData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAlmDetails(updData);
	}
	
	public ArrayList getAmlDetails(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getAmlDetails(customerData);
	}
	
	public ArrayList getDealData(ArrayList<String> dealReqData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getDealData(dealReqData);
	}
	
	public ArrayList getUserRecord(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getUserRecord(customerData);
	}
	
	public ArrayList getUserDetailsBene(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getUserDetailsBene(customerData);
	}
	
	public ArrayList getSpotRateDate(ArrayList<String> spotDateReq, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getSpotRateDate(spotDateReq);
	}
	
	public ArrayList getReceiverRecords(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getReceiverRecords(customerData);
	}
	
	public ArrayList getSenderRecords(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getSenderRecords(customerData);
	}
	
	public ArrayList getUserDataInfo(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getUserDataInfo(customerData);
	}
	
	public ArrayList getFrmTransactionRecords(ArrayList<String> txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getFrmTransactionRecords(txnData);
	}
	
	public ArrayList getClientApiData(ArrayList<String> txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getClientApiData(txnData);
	}
	
	public int updatePanDetails(ArrayList<String> updData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updatePanDetails(updData);
	}
	
	public ArrayList getCustomerValidationData(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getCustomerValidationData(customerData);
	}
	public ArrayList getEquitasTokenFromDB(ArrayList<String> data, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getEquitasTokenFromDB(data);
	}
	public int updateAccessTokenInDB(ArrayList<String> updData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.updateAccessTokenInDB(updData);
	}
	
	public ArrayList getLastLoginTsData(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getLastLoginTsData(customerData); 
	}
	
	public ArrayList getOtpAttemptDetails(ArrayList<String> customerData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.getOtpAttemptDetails(customerData); 
	}

	public int resetOtpAttempt(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.resetOtpAttempt(insData);
	}
	
	
	public int insertOrUpdateOtpAttempt(ArrayList<String> insData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return integrations.insertOrUpdateOtpAttempt(insData);
	}
	//---------------- END OF BUSINESS METHODS  ------------------------
	
	//Implementing SessionBeanInterface methods....//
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
