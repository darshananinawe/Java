package com.api.remitGuru.webapi.entity;

//Request DTO for Branch Locator API Integration

public class BranchLocatorRequestDTO extends RemitAPIRequestDTO{
   
	
    private Integer pincode;
    private Integer noOfBranches;
    
    private String remitRequestId;
    private String addressType; 
    
    public Integer getPincode() {
        return pincode;
    }
    
    public void setPincode(Integer pincode) {
        this.pincode = pincode;
    }
    
    public Integer getNoOfBranches() {
        return noOfBranches;
    }
    
    public void setNoOfBranches(Integer noOfBranches) {
        this.noOfBranches = noOfBranches;
    }
    
    public String getRemitRequestId() {
        return remitRequestId;
    }
    
    public void setRemitRequestId(String remitRequestId) {
        this.remitRequestId = remitRequestId;
    }
    
    public String getAddressType() {
        return addressType;
    }
    
    public void setAddressType(String addressType) {
        this.addressType = addressType;
    }
    
    @Override
    public String toString() {
        return "BranchLocatorRequestDTO{" +
                "pincode=" + pincode +
                ", noOfBranches=" + noOfBranches +
                ", remitRequestId='" + remitRequestId + '\'' +
                ", addressType='" + addressType + '\'' +
                '}';
    }
}

