package com.api.remitGuru.webapi.entity;

public class ViAmericaUploadDocRequestDTO extends RemitAPIRequestXSSByPassDTO{
	private String viaIdToken;
	private String idSenderGlobal;
	private String iddoc;
	private String imageToUpload;
	private String loginId;
	
	public String getViaIdToken() {
		return viaIdToken;
	}
	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}
	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}
	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}
	public String getIddoc() {
		return iddoc;
	}
	public void setIddoc(String iddoc) {
		this.iddoc = iddoc;
	}
	public String getImageToUpload() {
		return imageToUpload;
	}
	public void setImageToUpload(String imageToUpload) {
		this.imageToUpload = imageToUpload;
	}
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	@Override
	public String toString() {
		return "ViAmericaUploadDocRequestDTO [viaIdToken=" + viaIdToken + ", idSenderGlobal=" + idSenderGlobal + ", iddoc=" + iddoc + ", imageToUpload=" + imageToUpload + ",loginId=" + loginId +"]";
	}
}
