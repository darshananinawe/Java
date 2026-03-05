package com.api.remitGuru.webapi.entity;

public class TxnAdditionalDtlsRequestDTO extends RemitAPIRequestDTO {
		
	private String rgtn;		
	private String sofId;			
	private String sofName;			
	private String sofFirstName;	
	private String sofMiddleName;		
	private String sofLastName;		
	private String sofFullName;		
	private String sofaccountNo;	
	private String policyNo;	
	private String sofIdentifNo;	
	private String purposeId;		
	private String purposeName;		
	private String purposeFirstName;
	private String purposeMiddleName;	
	private String purposeLastName;		
	private String purposeFullName;		
	private String purposeaccountNo;
	private String purposepolicyNo;	
	private String purposeIdentifNo;
	private String uniqueRefNo;

	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getSofId() {
		return sofId;
	}
	public void setSofId(String sofId) {
		this.sofId = sofId;
	}
	public String getSofName() {
		return sofName;
	}
	public void setSofName(String sofName) {
		this.sofName = sofName;
	}
	public String getSofFirstName() {
		return sofFirstName;
	}
	public void setSofFirstName(String sofFirstName) {
		this.sofFirstName = sofFirstName;
	}
	public String getSofMiddleName() {
		return sofMiddleName;
	}
	public void setSofMiddleName(String sofMiddleName) {
		this.sofMiddleName = sofMiddleName;
	}
	public String getSofLastName() {
		return sofLastName;
	}
	public void setSofLastName(String sofLastName) {
		this.sofLastName = sofLastName;
	}
	public String getSofFullName() {
		return sofFullName;
	}
	public void setSofFullName(String sofFullName) {
		this.sofFullName = sofFullName;
	}
	public String getSofaccountNo() {
		return sofaccountNo;
	}
	public void setSofaccountNo(String sofaccountNo) {
		this.sofaccountNo = sofaccountNo;
	}
	public String getPolicyNo() {
		return policyNo;
	}
	public void setPolicyNo(String policyNo) {
		this.policyNo = policyNo;
	}
	public String getSofIdentifNo() {
		return sofIdentifNo;
	}
	public void setSofIdentifNo(String sofIdentifNo) {
		this.sofIdentifNo = sofIdentifNo;
	}
	public String getPurposeId() {
		return purposeId;
	}
	public void setPurposeId(String purposeId) {
		this.purposeId = purposeId;
	}
	public String getPurposeName() {
		return purposeName;
	}
	public void setPurposeName(String purposeName) {
		this.purposeName = purposeName;
	}
	public String getPurposeFirstName() {
		return purposeFirstName;
	}
	public void setPurposeFirstName(String purposeFirstName) {
		this.purposeFirstName = purposeFirstName;
	}
	public String getPurposeMiddleName() {
		return purposeMiddleName;
	}
	public void setPurposeMiddleName(String purposeMiddleName) {
		this.purposeMiddleName = purposeMiddleName;
	}
	public String getPurposeLastName() {
		return purposeLastName;
	}
	public void setPurposeLastName(String purposeLastName) {
		this.purposeLastName = purposeLastName;
	}
	public String getPurposeFullName() {
		return purposeFullName;
	}
	public void setPurposeFullName(String purposeFullName) {
		this.purposeFullName = purposeFullName;
	}
	public String getPurposeaccountNo() {
		return purposeaccountNo;
	}
	public void setPurposeaccountNo(String purposeaccountNo) {
		this.purposeaccountNo = purposeaccountNo;
	}
	public String getPurposepolicyNo() {
		return purposepolicyNo;
	}
	public void setPurposepolicyNo(String purposepolicyNo) {
		this.purposepolicyNo = purposepolicyNo;
	}
	public String getPurposeIdentifNo() {
		return purposeIdentifNo;
	}
	public void setPurposeIdentifNo(String purposeIdentifNo) {
		this.purposeIdentifNo = purposeIdentifNo;
	}
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}
	public void setUniqueRefNo(String uniqueRefNo) {
		this.uniqueRefNo = uniqueRefNo;
	}
	@Override
	public String toString() {
		return "TxnAdditionalDtlsRequestDTO [rgtn=" + rgtn + ", sofId=" + sofId + ", sofName=" + sofName
				+ ", sofFirstName=" + sofFirstName + ", sofMiddleName=" + sofMiddleName + ", sofLastName=" + sofLastName
				+ ", sofFullName=" + sofFullName + ", sofaccountNo=" + sofaccountNo + ", policyNo=" + policyNo
				+ ", sofIdentifNo=" + sofIdentifNo + ", purposeId=" + purposeId + ", purposeName=" + purposeName
				+ ", purposeFirstName=" + purposeFirstName + ", purposeMiddleName=" + purposeMiddleName
				+ ", purposeLastName=" + purposeLastName + ", purposeFullName=" + purposeFullName
				+ ", purposeaccountNo=" + purposeaccountNo + ", purposepolicyNo=" + purposepolicyNo
				+ ", purposeIdentifNo=" + purposeIdentifNo + ", uniqueRefNo=" + uniqueRefNo + "]";
	}

}
