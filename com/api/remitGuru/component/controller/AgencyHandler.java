package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface AgencyHandler {

	public int checkAgencyExists(String groupId, String agencyName, Map<String, String> requestThreadAttributes);
	
	public int createAgency(ArrayList formData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getAgencyList(String groupId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getBranchList(String groupId, String agencyId, String isActive, Map<String, String> requestThreadAttributes);

	public ArrayList getAgencyDts(String groupId, String agencyId, String recordStatus, String isActive, Map<String, String> requestThreadAttributes);
	
}
