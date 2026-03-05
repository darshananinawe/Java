package com.api.remitGuru.webapi.entity;

public class SenderAccountNumberRespDTO extends RemitAPIResponseDTO 
{
	private String accBalance ;

	public String getAccBalance() {
		return accBalance;
	}

	public void setAccBalance(String accBalance) {
		this.accBalance = accBalance;
	}

	@Override
	public String toString() {
		return "SenderAccountNumberRespDTO [accBalance=" + accBalance + "]";
	}

}
