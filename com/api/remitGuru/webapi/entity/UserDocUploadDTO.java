package com.api.remitGuru.webapi.entity;

public class UserDocUploadDTO extends RemitAPIRequestXSSByPassDTO {

	private String docType;
	private String docExtension;
	private String docName;
	private String docSize;
	private String document;
	private String docIssueDate;
	private String docExpiryDate;
	private String docIdOrigin;
	private String docIdNumber;
	private String recvNickName;
	private String invoiceId;
	private String typeOfDocument;
	private String reason;
	private String reqCount;
	private String docOrder;
	private String userRefIdInfo;
	private String agentId;
	
	private String txnRefNo;
	private String agencyId;
	private String agencyToken;
    private String source;
    private String uploadCount;
    
	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getAgencyId() {
		return agencyId;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}

	public String getAgencyToken() {
		return agencyToken;
	}

	public void setAgencyToken(String agencyToken) {
		this.agencyToken = agencyToken;
	}

	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getUserRefIdInfo() {
		return userRefIdInfo;
	}

	public void setUserRefIdInfo(String userRefIdInfo) {
		this.userRefIdInfo = userRefIdInfo;
	}

	public String getDocOrder() {
		return docOrder;
	}

	public void setDocOrder(String docOrder) {
		this.docOrder = docOrder;
	}

	public String getReqCount() {
		return reqCount;
	}

	public void setReqCount(String reqCount) {
		this.reqCount = reqCount;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getTypeOfDocument() {
		return typeOfDocument;
	}

	public void setTypeOfDocument(String typeOfDocument) {
		this.typeOfDocument = typeOfDocument;
	}

	public String getDocType() {
		return docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDocExtension() {
		return docExtension;
	}

	public void setDocExtension(String docExtension) {
		this.docExtension = docExtension;
	}

	public String getDocName() {
		return docName;
	}

	public void setDocName(String docName) {
		this.docName = docName;
	}

	public String getDocSize() {
		return docSize;
	}

	public void setDocSize(String docSize) {
		this.docSize = docSize;
	}

	public String getDocument() {
		return document;
	}

	public void setDocument(String document) {
		this.document = document;
	}
	
	public String getDocIssueDate() {
		return docIssueDate;
	}

	public void setDocIssueDate(String docIssueDate) {
		this.docIssueDate = docIssueDate;
	}

	public String getDocExpiryDate() {
		return docExpiryDate;
	}

	public void setDocExpiryDate(String docExpiryDate) {
		this.docExpiryDate = docExpiryDate;
	}

	public String getDocIdOrigin() {
		return docIdOrigin;
	}

	public void setDocIdOrigin(String docIdOrigin) {
		this.docIdOrigin = docIdOrigin;
	}
	
	public String getDocIdNumber() {
		return docIdNumber;
	}

	public void setDocIdNumber(String docIdNumber) {
		this.docIdNumber = docIdNumber;
	}
	
	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getInvoiceId() {
		return invoiceId;
	}
	public void setInvoiceId(String invoiceId) {
		this.invoiceId = invoiceId;
	}
	
	public String getUploadCount() {
		return uploadCount;
	}

	public void setUploadCount(String uploadCount) {
		this.uploadCount = uploadCount;
	}

	@Override
	public String toString() {
		return "UserDocUploadDTO [docType=" + docType + ", docExtension=" + docExtension + ", docName=" + docName
				+ ", docSize=" + docSize + ", document=" + document + ", docIssueDate=" + docIssueDate
				+ ", docExpiryDate=" + docExpiryDate + ", docIdOrigin=" + docIdOrigin + ", docIdNumber=" + docIdNumber
				+ ", recvNickName=" + recvNickName + ", invoiceId=" + invoiceId + ", typeOfDocument=" + typeOfDocument
				+ ", reason=" + reason + ", reqCount=" + reqCount + ", docOrder=" + docOrder + ", userRefIdInfo="
				+ userRefIdInfo + ", agentId=" + agentId + ", txnRefNo=" + txnRefNo + ", agencyId=" + agencyId
				+ ", agencyToken=" + agencyToken + ", source=" + source + ", uploadCount=" + uploadCount + "]";
	}	
}
