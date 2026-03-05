package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public interface DealBookingHandler {

	public int addLotFunding(ArrayList credDealData, Map<String, String> requestThreadAttributes);
	
	public LinkedHashMap<String,String> processAgentLotFunding(ArrayList agentLotData, Map<String, String> requestThreadAttributes);
	
	public int updLotFuningStatus(ArrayList<String> lotFundfData, Map<String, String> requestThreadAttributes);
	
	public String checkLotPositionExists(ArrayList<String> lotFundfData, Map<String, String> requestThreadAttributes);
	
	public boolean updateLotPosition(ArrayList<String> lotFundfData, Map<String, String> requestThreadAttributes);
	
	public int insertLotPostionEntry(ArrayList<String> lotFundfData, ArrayList dealConfigData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealConfigData(ArrayList lotFundfData, Map<String, String> requestThreadAttributes);
	
	public int addStatementEntry(ArrayList statementData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getInterimCountryCurrency(String groupId, Map<String, String> requestThreadAttributes);
	
	public int addDealConfigMaster(ArrayList insData, Map<String, String> requestThreadAttributes);
	
	public int checkDealConfigExists(ArrayList insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealConfigDetails(ArrayList dealConfigData, Map<String, String> requestThreadAttributes);
	
	public int modifyDealConfigMaster(ArrayList configData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealLotData(String groupId, String noopDay, String agencyId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getNoopLimit(String groupId, String noopDay, String agencyId, String amount, String interimSendAmount, Map<String, String> requestThreadAttributes);

	public ArrayList getActiveCredenceWebTicket(String groupId, String interval, Map<String, String> requestThreadAttributes);
	
	public ArrayList getGroupCorridorDtl(String groupId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getGroupCorridorDtl(ArrayList formData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getTenorType(ArrayList rateData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getWeightBasedRate(ArrayList agencyData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getGroupCorridorRateDtl(String groupId, Map<String, String> requestThreadAttributes);
	
}
