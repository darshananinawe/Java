package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.DealBookingHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class DealBookingController implements WebController  {

	Context 			ctx  	= null;
	DealBookingHandler	dbh 	= null;	

	public void doLookUp() {

		if (dbh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dbh = (DealBookingHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dbh = HandlerBeanConfig.get(DealBookingHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "DealBookingControllerde.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	public int addLotFunding(ArrayList credDealData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.addLotFunding(credDealData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public LinkedHashMap<String,String> processAgentLotFunding(ArrayList agentLotData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.processAgentLotFunding(agentLotData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updLotFuningStatus(ArrayList<String> lotFundfData) {
	
		if (dbh == null) {
			doLookUp();
		}
		return dbh.updLotFuningStatus(lotFundfData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String checkLotPositionExists(ArrayList<String> lotFundfData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.checkLotPositionExists(lotFundfData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public boolean updateLotPosition(ArrayList<String> lotFundfData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.updateLotPosition(lotFundfData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertLotPostionEntry(ArrayList<String> lotFundfData, ArrayList dealConfigData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.insertLotPostionEntry(lotFundfData, dealConfigData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDealConfigData(ArrayList lotFundfData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getDealConfigData(lotFundfData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addStatementEntry(ArrayList statementData) {
	
		if (dbh == null) {
			doLookUp();
		}
		return dbh.addStatementEntry(statementData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getInterimCountryCurrency(String groupId) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getInterimCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addDealConfigMaster(ArrayList insData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.addDealConfigMaster(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkDealConfigExists(ArrayList insData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.checkDealConfigExists(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDealConfigDetails(ArrayList dealConfigData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getDealConfigDetails(dealConfigData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyDealConfigMaster(ArrayList configData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.modifyDealConfigMaster(configData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDealLotData(String groupId, String noopDay, String agencyId) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getDealLotData(groupId, noopDay, agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getNoopLimit(String groupId, String noopDay, String agencyId, String amount, String interimSendAmount) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getNoopLimit(groupId, noopDay, agencyId, amount, interimSendAmount, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getActiveCredenceWebTicket(String groupId, String interval) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getActiveCredenceWebTicket(groupId, interval, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCorridorDtl(String groupId)  {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getGroupCorridorDtl(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getGroupCorridorDtl(ArrayList formData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getGroupCorridorDtl(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTenorType(ArrayList rateData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getTenorType(rateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWeightBasedRate(ArrayList agencyData) {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getWeightBasedRate(agencyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCorridorRateDtl(String groupId)  {
		
		if (dbh == null) {
			doLookUp();
		}
		return dbh.getGroupCorridorRateDtl(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "DealBookingController -- WEB Contoller.";
	}
}
