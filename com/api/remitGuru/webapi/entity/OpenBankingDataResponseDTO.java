package com.api.remitGuru.webapi.entity;

public class OpenBankingDataResponseDTO extends RemitAPIResponseDTO{
	
	private String  ob_trans_id;
	private String  redirect_url;
	private String  apiStatus;
	
	public String getApiStatus() {
		return apiStatus;
	}

	public void setApiStatus(String apiStatus) {
		this.apiStatus = apiStatus;
	}

	public String getOb_trans_id() {
		return ob_trans_id;
	}

	public void setOb_trans_id(String ob_trans_id) {
		this.ob_trans_id = ob_trans_id;
	}

	public String getRedirect_url() {
		return redirect_url;
	}

	public void setRedirect_url(String redirect_url) {
		this.redirect_url = redirect_url;
	}

	@Override
	public String toString() {
		return "OpenBankingDataResponseDTO [ob_trans_id=" + ob_trans_id + ", redirect_url=" + redirect_url
				+ ", apiStatus=" + apiStatus + "]";
	}
	

}
