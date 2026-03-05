package com.api.remitGuru.webapi.entity;

public class MobileVerificationResponseDTO extends RemitAPIResponseDTO {
    
    private String status;              // SUCCESS/FAILED
    private String message;             // Success or error message
    private String errorCode;           // Error code if failed
    private String verificationLink;    // Generated verification link
    private String mobileNumber;        // Mobile number (masked)
    private String verificationStatus;  // PENDING/VERIFIED/EXPIRED
    private String verifiedAt;          // ISO timestamp
    
    // Constructors
    public MobileVerificationResponseDTO() {}
    
    // Getters and Setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public String getVerificationLink() {
        return verificationLink;
    }
    
    public void setVerificationLink(String verificationLink) {
        this.verificationLink = verificationLink;
    }
    
    public String getMobileNumber() {
        return mobileNumber;
    }
    
    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
    
    public String getVerificationStatus() {
        return verificationStatus;
    }
    
    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
    
    public String getVerifiedAt() {
        return verifiedAt;
    }
    
    public void setVerifiedAt(String verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
    
    @Override
    public String toString() {
        return "MobileVerificationResponseDTO{status='" + status + "', message='" + message + 
               "', errorCode='" + errorCode + "', verificationLink='" + verificationLink +
               "', mobileNumber='" + mobileNumber + "', verificationStatus='" + verificationStatus + 
               "', verifiedAt='" + verifiedAt + "'}";
    }
}
