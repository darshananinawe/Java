package com.demo;

public class FircoTest {
   
    public static void main(String[] args) {
    	
        String flag , header = "", typeHead = "", format = "", messageId= "", recordKey = "", symerical = "",
                TYPICVO = "", byPassReview = "", command = "", applicationCode = "", userCode = "", entity = "",
                userData = "", nameOfRecord = "", addressOfRecord = "", cityOfRecord = "", countryOfRecord = "",
                stateOfRecord = "", placeOfBirthRecord = "", dateOfBirthRecord = "", userInformation1 = "", userInformation2 = "",
                accountNumber = "",searchCode = "", passportNumber = "", bicCode = "", nationalIdentificationNo = "", systemId = "", statusBehaviour = "", statusName= "" ;
       
        flag = "001"; // 3 bytes
        header = "FFF001"; // 6 bytes
        typeHead = "1"; // 1 bytes
        format = rightpad("ICICI",16); // 16 bytes
        messageId = rightpad("43032971E8387A_P", 64);
        recordKey = rightpad("43032971E8387A_P", 256);
        symerical = rightpad("", 1);
        TYPICVO = rightpad("I", 1);
        byPassReview = rightpad("0", 1);
        command = rightpad("1", 16);
        applicationCode = rightpad("ORP", 8);
        userCode = rightpad("", 16);
        entity = rightpad("UK_REMT_M2IUK", 32);
        userData = rightpad("", 256);
        nameOfRecord = rightpad("", 300);
        addressOfRecord = rightpad("", 300);
        cityOfRecord = rightpad("", 100);
        countryOfRecord = rightpad("", 100);
        stateOfRecord = rightpad("", 100);
        placeOfBirthRecord = rightpad("", 256);
        dateOfBirthRecord = rightpad("", 32);
        userInformation1 = rightpad("", 256);
        userInformation2 = rightpad("", 256);
        accountNumber = rightpad("", 256);
        searchCode = rightpad("", 36);
        passportNumber = rightpad("", 128);
        bicCode = rightpad("", 192);
        nationalIdentificationNo = rightpad("", 128);
        systemId = rightpad("", 64);
        statusBehaviour = rightpad("0", 1);
        statusName = rightpad("", 10);
       
        String strFinalData = flag + header + typeHead + format + messageId + recordKey + symerical + TYPICVO + byPassReview + command + applicationCode + userCode + entity + userData + nameOfRecord + addressOfRecord + cityOfRecord + countryOfRecord + stateOfRecord + placeOfBirthRecord + dateOfBirthRecord + userInformation1 + userInformation2 + accountNumber + searchCode + passportNumber + bicCode + nationalIdentificationNo + systemId + statusBehaviour + statusName +":";
              System.out.println(strFinalData);
    }
   
    public static String rightpad(String text, int length) {
        return String.format("%-" + length + "." + length + "s", text);
    }
   

}
