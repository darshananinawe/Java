package com.api.remitGuru.webapi.entity;

public class AUBankIntegrationRequestDTO extends RemitAPIRequestDTO{
	private String txnRefNo;
	private String accessToken;
	private String TransactionBranch;
	private String auRequestId;
	private String OriginatingChannel;
	private String AccountNumber;
	private String HoldAmount;
	private String ReasonForEarMark;
	private String EarMarkType;
	private String HoldNarrative;
	private String IPOreferenceNo;
	private String UserReferenceNumber;
	private String CustomerId;
	private String auChannel;
	private String mobileNumber;
	private String aadhaarNumber;
	private String panNumber;
	private String password;
	private String username;
	private String image;
	private String identifierTag;
	private String icon;
	private String notificationCategory;
	private String body;
	private String priority;
	private String templateId;
	private String title;
	private String ctaaction;
	private String merchantKey;
	private String cdDate;
	private String cdBy;
	private String merchantId;
	private String otptype;
	private String otplength;
	private String otptimeout;
	private String msgContent;
	private String custRef;
	private String emailId;
	private String emailContent;
	private String emailfromaddress;
	private String emailSubject;
	private String otp;
	private String ssoData;
	private String recvCurrency;
	private String applicantName;
	private String beneficiaryName;
	private String beneficiaryBank;
	private String intermediaryBank;
	private String rgtn;
	private String referenceNumber;
	private String glRefrenceNo;
	private String toAccount;
	private String fromAccount;
	private String custDataType;
	private String transactionAmount;
	private String postingDate;
	private String narrative;
	private String chequeNumber;
	private String valueDate;
	private String swift_grant_type;	
	private String swift_assertion;	
	private String swift_scope;
	private String uetr;
	private String source;
	private String ssoToken;
	private String ifsc;
	private String custName;              
    private String count;                 
    private String token;                
    private String verificationLink;      
    private String verificationStatus;    
    private String verifiedAt;            
    private String securityCode;
	
	public String getSsoToken() {
		return ssoToken;
	}

	public void setSsoToken(String ssoToken) {
		this.ssoToken = ssoToken;
	}

	public String getChequeNumber() {
		return chequeNumber;
	}

	public void setChequeNumber(String chequeNumber) {
		this.chequeNumber = chequeNumber;
	}

	public String getValueDate() {
		return valueDate;
	}

	public void setValueDate(String valueDate) {
		this.valueDate = valueDate;
	}

	public String getNarrative() {
		return narrative;
	}

	public void setNarrative(String narrative) {
		this.narrative = narrative;
	}

	public String getPostingDate() {
		return postingDate;
	}

	public void setPostingDate(String postingDate) {
		this.postingDate = postingDate;
	}

	public String getTransactionAmount() {
		return transactionAmount;
	}

	public void setTransactionAmount(String transactionAmount) {
		this.transactionAmount = transactionAmount;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	
	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getTransactionBranch() {
		return TransactionBranch;
	}

	public void setTransactionBranch(String transactionBranch) {
		TransactionBranch = transactionBranch;
	}
	
	public String getAuRequestId() {
		return auRequestId;
	}

	public void setAuRequestId(String auRequestId) {
		this.auRequestId = auRequestId;
	}

	public String getOriginatingChannel() {
		return OriginatingChannel;
	}

	public void setOriginatingChannel(String originatingChannel) {
		OriginatingChannel = originatingChannel;
	}

	public String getAccountNumber() {
		return AccountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		AccountNumber = accountNumber;
	}

	public String getHoldAmount() {
		return HoldAmount;
	}

	public void setHoldAmount(String holdAmount) {
		HoldAmount = holdAmount;
	}

	public String getReasonForEarMark() {
		return ReasonForEarMark;
	}

	public void setReasonForEarMark(String reasonForEarMark) {
		ReasonForEarMark = reasonForEarMark;
	}

	public String getEarMarkType() {
		return EarMarkType;
	}

	public void setEarMarkType(String earMarkType) {
		EarMarkType = earMarkType;
	}

	public String getHoldNarrative() {
		return HoldNarrative;
	}

	public void setHoldNarrative(String holdNarrative) {
		HoldNarrative = holdNarrative;
	}

	public String getIPOreferenceNo() {
		return IPOreferenceNo;
	}

	public void setIPOreferenceNo(String iPOreferenceNo) {
		IPOreferenceNo = iPOreferenceNo;
	}

	public String getUserReferenceNumber() {
		return UserReferenceNumber;
	}

	public void setUserReferenceNumber(String userReferenceNumber) {
		UserReferenceNumber = userReferenceNumber;
	}
	
	public String getCustomerId() {
		return CustomerId;
	}

	public void setCustomerId(String customerId) {
		CustomerId = customerId;
	}

	public String getAuChannel() {
		return auChannel;
	}

	public void setAuChannel(String auChannel) {
		this.auChannel = auChannel;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getAadhaarNumber() {
		return aadhaarNumber;
	}

	public void setAadhaarNumber(String aadhaarNumber) {
		this.aadhaarNumber = aadhaarNumber;
	}

	public String getPanNumber() {
		return panNumber;
	}

	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}
	
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getIdentifierTag() {
		return identifierTag;
	}

	public void setIdentifierTag(String identifierTag) {
		this.identifierTag = identifierTag;
	}

	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}

	public String getNotificationCategory() {
		return notificationCategory;
	}

	public void setNotificationCategory(String notificationCategory) {
		this.notificationCategory = notificationCategory;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public String getTemplateId() {
		return templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCtaaction() {
		return ctaaction;
	}

	public void setCtaaction(String ctaaction) {
		this.ctaaction = ctaaction;
	}

	public String getMerchantKey() {
		return merchantKey;
	}

	public void setMerchantKey(String merchantKey) {
		this.merchantKey = merchantKey;
	}

	public String getCdDate() {
		return cdDate;
	}

	public void setCdDate(String cdDate) {
		this.cdDate = cdDate;
	}

	public String getCdBy() {
		return cdBy;
	}

	public void setCdBy(String cdBy) {
		this.cdBy = cdBy;
	}

	public String getMerchantId() {
		return merchantId;
	}

	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}

	public String getOtptype() {
		return otptype;
	}

	public void setOtptype(String otptype) {
		this.otptype = otptype;
	}

	public String getOtplength() {
		return otplength;
	}

	public void setOtplength(String otplength) {
		this.otplength = otplength;
	}

	public String getOtptimeout() {
		return otptimeout;
	}

	public void setOtptimeout(String otptimeout) {
		this.otptimeout = otptimeout;
	}

	public String getMsgContent() {
		return msgContent;
	}

	public void setMsgContent(String msgContent) {
		this.msgContent = msgContent;
	}

	public String getCustRef() {
		return custRef;
	}

	public void setCustRef(String custRef) {
		this.custRef = custRef;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getEmailContent() {
		return emailContent;
	}

	public void setEmailContent(String emailContent) {
		this.emailContent = emailContent;
	}

	public String getEmailfromaddress() {
		return emailfromaddress;
	}

	public void setEmailfromaddress(String emailfromaddress) {
		this.emailfromaddress = emailfromaddress;
	}

	public String getEmailSubject() {
		return emailSubject;
	}

	public void setEmailSubject(String emailSubject) {
		this.emailSubject = emailSubject;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getSsoData() {
		return ssoData;
	}

	public void setSsoData(String ssoData) {
		this.ssoData = ssoData;
	}

	public String getRecvCurrency() {
		return recvCurrency;
	}

	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
	}

	public String getApplicantName() {
		return applicantName;
	}

	public void setApplicantName(String applicantName) {
		this.applicantName = applicantName;
	}

	public String getBeneficiaryName() {
		return beneficiaryName;
	}

	public void setBeneficiaryName(String beneficiaryName) {
		this.beneficiaryName = beneficiaryName;
	}

	public String getBeneficiaryBank() {
		return beneficiaryBank;
	}

	public void setBeneficiaryBank(String beneficiaryBank) {
		this.beneficiaryBank = beneficiaryBank;
	}

	public String getIntermediaryBank() {
		return intermediaryBank;
	}

	public void setIntermediaryBank(String intermediaryBank) {
		this.intermediaryBank = intermediaryBank;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getReferenceNumber() {
		return referenceNumber;
	}

	public void setReferenceNumber(String referenceNumber) {
		this.referenceNumber = referenceNumber;
	}

	public String getCustDataType() {
		return custDataType;
	}

	public void setCustDataType(String custDataType) {
		this.custDataType = custDataType;
	}

	public String getGlRefrenceNo() {
		return glRefrenceNo;
	}

	public void setGlRefrenceNo(String glRefrenceNo) {
		this.glRefrenceNo = glRefrenceNo;
	}

	public String getToAccount() {
		return toAccount;
	}

	public void setToAccount(String toAccount) {
		this.toAccount = toAccount;
	}

	public String getFromAccount() {
		return fromAccount;
	}

	public void setFromAccount(String fromAccount) {
		this.fromAccount = fromAccount;
	}

	public String getSwift_grant_type() {
		return swift_grant_type;
	}

	public void setSwift_grant_type(String swift_grant_type) {
		this.swift_grant_type = swift_grant_type;
	}

	public String getSwift_assertion() {
		return swift_assertion;
	}

	public void setSwift_assertion(String swift_assertion) {
		this.swift_assertion = swift_assertion;
	}

	public String getSwift_scope() {
		return swift_scope;
	}

	public void setSwift_scope(String swift_scope) {
		this.swift_scope = swift_scope;
	}
	public String getUetr() {

		return uetr;
	}
	public void setUetr(String uetr) {
	       this.uetr = uetr;
	}
	public String getSource() {

		return source;
	}
	public void setSource(String source) {
		
	       this.source = source;
	}
	public String getIfsc() {
	    return ifsc;
	}

	public void setIfsc(String ifsc) {
	    this.ifsc = ifsc;
	}
	public String getCustName() {
        return custName;
    }
    
    public void setCustName(String custName) {
        this.custName = custName;
    }
    
    public String getCount() {
        return count;
    }
    
    public void setCount(String count) {
        this.count = count;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getVerificationLink() {
        return verificationLink;
    }
    
    public void setVerificationLink(String verificationLink) {
        this.verificationLink = verificationLink;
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
		
    public String getSecurityCode() {
        return securityCode;
    }
    public void setSecurityCode(String securityCode) {
        this.securityCode = securityCode;
    }
	
	@Override
	public String toString() {
		return "AUBankIntegrationRequestDTO [txnRefNo=" + txnRefNo + ", accessToken=" + accessToken
				+ ", TransactionBranch=" + TransactionBranch + ", auRequestId=" + auRequestId + ", OriginatingChannel="
				+ OriginatingChannel + ", AccountNumber=" + AccountNumber + ", HoldAmount=" + HoldAmount
				+ ", ReasonForEarMark=" + ReasonForEarMark + ", EarMarkType=" + EarMarkType + ", HoldNarrative="
				+ HoldNarrative + ", IPOreferenceNo=" + IPOreferenceNo + ", UserReferenceNumber=" + UserReferenceNumber
				+ ", CustomerId=" + CustomerId + ", auChannel=" + auChannel + ", mobileNumber=" + mobileNumber
				+ ", aadhaarNumber=" + aadhaarNumber + ", panNumber=" + panNumber + ", password=" + password
				+ ", username=" + username + ", image=" + image + ", identifierTag=" + identifierTag + ", icon=" + icon
				+ ", notificationCategory=" + notificationCategory + ", body=" + body + ", priority=" + priority
				+ ", templateId=" + templateId + ", title=" + title + ", ctaaction=" + ctaaction + ", merchantKey="
				+ merchantKey + ", cdDate=" + cdDate + ", cdBy=" + cdBy + ", merchantId=" + merchantId + ", otptype="
				+ otptype + ", otplength=" + otplength + ", otptimeout=" + otptimeout + ", msgContent=" + msgContent
				+ ", custRef=" + custRef + ", emailId=" + emailId + ", emailContent=" + emailContent
				+ ", emailfromaddress=" + emailfromaddress + ", emailSubject=" + emailSubject + ", otp=" + otp
				+ ", ssoData=" + ssoData + ", recvCurrency=" + recvCurrency + ", applicantName=" + applicantName
				+ ", beneficiaryName=" + beneficiaryName + ", beneficiaryBank=" + beneficiaryBank
				+ ", intermediaryBank=" + intermediaryBank + ", rgtn=" + rgtn + ", referenceNumber=" + referenceNumber
				+ ", glRefrenceNo=" + glRefrenceNo + ", toAccount=" + toAccount + ", fromAccount=" + fromAccount
				+ ", custDataType=" + custDataType + ", transactionAmount=" + transactionAmount + ", postingDate="
				+ postingDate + ", narrative=" + narrative + ", chequeNumber=" + chequeNumber + ", valueDate="
				+ valueDate + ", swift_grant_type=" + swift_grant_type + ", swift_assertion=" + swift_assertion 
				+ ", swift_scope=" + swift_scope + ", uetr=" + uetr +  ", source=" + source +", ssoToken=" + ssoToken  + ", ifsc=" + ifsc           
                + ", custName=" + custName + ", count=" + count + ", token=" + token + ", verificationLink=" + verificationLink 
                + ", verificationStatus=" + verificationStatus 
                + ", verifiedAt=" + verifiedAt 
                + ", securityCode=" + securityCode + "]";
	}
}
