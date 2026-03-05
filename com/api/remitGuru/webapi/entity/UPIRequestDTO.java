package com.api.remitGuru.webapi.entity;

public class UPIRequestDTO extends RemitAPIRequestDTO {

	// for Client Handshake
	private String pspRefNo;
	private String userName;
	private String oldPassword;
	private String newPassword;
	private String deviceId;
	private String simId;
	private String geoCode;
	private String location;
	private String ip;
	private String os;
	private String deviceType;
	private String appName;
	private String capability;
	private String androidId;
	private String bluetoothMac;
	private String wifiMac;

	// for Access Token
	private String upiClientId;
	private String upiClientSecret;
	private String username;
	private String password;

	// fr VPA Check
	private String pgmerchantId;
	private String vpa;
	private String status;
	private String seqNumber;

	public String getPgmerchantId() {
		return pgmerchantId;
	}

	public void setPgmerchantId(String pgmerchantId) {
		this.pgmerchantId = pgmerchantId;
	}

	public String getVpa() {
		return vpa;
	}

	public void setVpa(String vpa) {
		this.vpa = vpa;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSeqNumber() {
		return seqNumber;
	}

	public void setSeqNumber(String seqNumber) {
		this.seqNumber = seqNumber;
	}

	public String getPspRefNo() {
		return pspRefNo;
	}

	public void setPspRefNo(String pspRefNo) {
		this.pspRefNo = pspRefNo;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getOldPassword() {
		return oldPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getSimId() {
		return simId;
	}

	public void setSimId(String simId) {
		this.simId = simId;
	}

	public String getGeoCode() {
		return geoCode;
	}

	public void setGeoCode(String geoCode) {
		this.geoCode = geoCode;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getOs() {
		return os;
	}

	public void setOs(String os) {
		this.os = os;
	}

	public String getDeviceType() {
		return deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

	public String getAppName() {
		return appName;
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	public String getCapability() {
		return capability;
	}

	public void setCapability(String capability) {
		this.capability = capability;
	}

	public String getAndroidId() {
		return androidId;
	}

	public void setAndroidId(String androidId) {
		this.androidId = androidId;
	}

	public String getBluetoothMac() {
		return bluetoothMac;
	}

	public void setBluetoothMac(String bluetoothMac) {
		this.bluetoothMac = bluetoothMac;
	}

	public String getWifiMac() {
		return wifiMac;
	}

	public void setWifiMac(String wifiMac) {
		this.wifiMac = wifiMac;
	}

	public String getUpiClientId() {
		return upiClientId;
	}

	public void setUpiClientId(String upiClientId) {
		this.upiClientId = upiClientId;
	}

	public String getUpiClientSecret() {
		return upiClientSecret;
	}

	public void setUpiClientSecret(String upiClientSecret) {
		this.upiClientSecret = upiClientSecret;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Override
	public String toString() {
		return "UPIRequestDTO [pspRefNo=" + pspRefNo + ", userName=" + userName + ", deviceId=" + deviceId + ", simId=" + simId + ", geoCode=" + geoCode + ", location=" + location + ", ip=" + ip + ", os=" + os + ", deviceType=" + deviceType + ", appName=" + appName + ", capability=" + capability + ", androidId=" + androidId + ", bluetoothMac=" + bluetoothMac + ", wifiMac=" + wifiMac + ", upiClientId=" + upiClientId
				+ ", upiClientSecret=" + upiClientSecret + ", username=" + username + ", pgmerchantId=" + pgmerchantId + ", vpa=" + vpa + ", status=" + status + ", seqNumber=" + seqNumber + "]";
	}

}
