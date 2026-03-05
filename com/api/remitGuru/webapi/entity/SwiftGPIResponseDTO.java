package com.api.remitGuru.webapi.entity;

public class SwiftGPIResponseDTO extends RemitAPIResponseDTO {
    
    private String uetr;
    private String paymentStatus;
    private String transactionStatus;
    private String transactionStatusReason;
    private String settlementMethod;
    private String chargeBearer;
    private String forwardedTo;
    private String instructedAmount;
    private String instructedAmountCurrency;
    private String completedTimestamp;
    
    // Constructors
    public SwiftGPIResponseDTO() {
        super();
    }
    
    // Getters and Setters
    public String getUetr() {
        return uetr;
    }
    
    public void setUetr(String uetr) {
        this.uetr = uetr;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public String getTransactionStatus() {
        return transactionStatus;
    }
    
    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }
    
    public String getTransactionStatusReason() {
        return transactionStatusReason;
    }
    
    public void setTransactionStatusReason(String transactionStatusReason) {
        this.transactionStatusReason = transactionStatusReason;
    }
    
    public String getSettlementMethod() {
        return settlementMethod;
    }
    
    public void setSettlementMethod(String settlementMethod) {
        this.settlementMethod = settlementMethod;
    }
    
    public String getChargeBearer() {
        return chargeBearer;
    }
    
    public void setChargeBearer(String chargeBearer) {
        this.chargeBearer = chargeBearer;
    }
    
    public String getForwardedTo() {
        return forwardedTo;
    }
    
    public void setForwardedTo(String forwardedTo) {
        this.forwardedTo = forwardedTo;
    }
    
    public String getInstructedAmount() {
        return instructedAmount;
    }
    
    public void setInstructedAmount(String instructedAmount) {
        this.instructedAmount = instructedAmount;
    }
    
    public String getInstructedAmountCurrency() {
        return instructedAmountCurrency;
    }
    
    public void setInstructedAmountCurrency(String instructedAmountCurrency) {
        this.instructedAmountCurrency = instructedAmountCurrency;
    }
    
    public String getCompletedTimestamp() {
        return completedTimestamp;
    }
    
    public void setCompletedTimestamp(String completedTimestamp) {
        this.completedTimestamp = completedTimestamp;
    }
    
    @Override
    public String toString() {
        return "SwiftGPIResponseDTO{" +
                "uetr='" + uetr + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", transactionStatus='" + transactionStatus + '\'' +
                ", status='" + getStatus() + '\'' +
                '}';
    }
}
