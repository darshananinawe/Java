package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class PutInvoiceTxnResponseDTO extends RemitAPIResponseDTO{
	
private String tfpin;
private ArrayList<?> responseData;
private String hasNext;

public String getTfpin() {
	return tfpin;
}

public void setTfpin(String tfpin) {
	this.tfpin = tfpin;
}
public ArrayList<?> getResponseData() {
	return responseData;
}

public void setResponseData(ArrayList<?> responseData) {
	this.responseData = responseData;
}	

public String getHasNext() {
	return hasNext;
}

public void setHasNext(String hasNext) {
	this.hasNext = hasNext;
}




@Override
public String toString() {
	return "PutInvoiceTxnResponseDTO [tfpin=" + tfpin + ",responseData=" + responseData + ", hasNext=" + hasNext +", "
			+ "getResponseData()= "+ getResponseData() + ", getHasNext()=" + getHasNext() + "]";
}


}
