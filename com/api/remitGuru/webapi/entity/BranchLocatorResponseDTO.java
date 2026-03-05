package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class BranchLocatorResponseDTO extends RemitAPIResponseDTO {
	
	
	private ArrayList<?> responseData;
	
    
    public ArrayList<?> getResponseData() {
		return responseData;
	}

	public void setResponseData(ArrayList<?> responseData) {
		this.responseData = responseData;
	}

	private String branchData;
    
    public String getBranchData() {
        return branchData;
    }
    
    public void setBranchData(String branchData) {
        this.branchData = branchData;
    }
}