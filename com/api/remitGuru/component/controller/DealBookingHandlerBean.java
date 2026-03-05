package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.DealBooking;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(DealBookingHandler.class)
public class DealBookingHandlerBean implements DealBookingHandler {

	private  SessionContext sessionContext = null;

	DealBooking dealBooking = new DealBooking();
	
	public int addLotFunding(ArrayList credDealData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.addLotFunding(credDealData);
	}
	
	public LinkedHashMap<String,String> processAgentLotFunding(ArrayList agentLotData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.processAgentLotFunding(agentLotData);
	}
	
	public int updLotFuningStatus(ArrayList<String> lotFundfData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.updLotFuningStatus(lotFundfData);
	}
	
	public String checkLotPositionExists(ArrayList<String> lotFundfData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.checkLotPositionExists(lotFundfData);
	}
	
	public boolean updateLotPosition(ArrayList<String> lotFundfData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.updateLotPosition(lotFundfData);
	}
	
	public int insertLotPostionEntry(ArrayList<String> lotFundfData, ArrayList dealConfigData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.insertLotPostionEntry(lotFundfData, dealConfigData);
	}
	
	public ArrayList getDealConfigData(ArrayList lotFundfData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getDealConfigData(lotFundfData);
	}
	
	public int addStatementEntry(ArrayList statementData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.addStatementEntry(statementData);
	}
	
	public ArrayList getInterimCountryCurrency(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getInterimCountryCurrency(groupId);
	}
	
	public int addDealConfigMaster(ArrayList insData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.addDealConfigMaster(insData);
	}
	
	public int checkDealConfigExists(ArrayList insData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.checkDealConfigExists(insData);
	}
	
	public ArrayList getDealConfigDetails(ArrayList dealConfigData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getDealConfigDetails(dealConfigData);
	}
	
	public int modifyDealConfigMaster(ArrayList configData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.modifyDealConfigMaster(configData);
	}
	
	public ArrayList getDealLotData(String groupId, String noopDay, String agencyId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getDealLotData(groupId, noopDay, agencyId);
	}
	
	public ArrayList getNoopLimit(String groupId, String noopDay, String agencyId, String amount, String interimSendAmount, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getNoopLimit(groupId, noopDay, agencyId, amount, interimSendAmount);
	}
	
	public ArrayList getActiveCredenceWebTicket(String groupId, String interval,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getActiveCredenceWebTicket(groupId, interval);
	}
	
	public ArrayList getGroupCorridorDtl(String groupId, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getGroupCorridorDtl(groupId);
	}
	
	public ArrayList getGroupCorridorDtl(ArrayList formData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getGroupCorridorDtl(formData);
	}
	
	public ArrayList getTenorType(ArrayList rateData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getTenorType(rateData);
	}
	
	public ArrayList getWeightBasedRate(ArrayList agencyData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getWeightBasedRate(agencyData);
	}
	
	public ArrayList getGroupCorridorRateDtl(String groupId, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return dealBooking.getGroupCorridorRateDtl(groupId);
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

        return "DealBookingHandlerBean -- Stateless Session Bean.";
    }
}
