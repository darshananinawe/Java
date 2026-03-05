package com.api.remitGuru.webapi.entity;

public class AgencyTxnHistoryReqDTO extends RemitAPIRequestDTO{
	
		private String agentId;;
		private String statusCode;
		private String bookingDateFrom;
		private String bookingDateTo;
		
		
		public String getAgentId() {
			return agentId;
		}
		public void setAgentId(String agentId) {
			this.agentId = agentId;
		}
		public String getStatusCode() {
			return statusCode;
		}
		public void setStatusCode(String statusCode) {
			this.statusCode = statusCode;
		}
		public String getBookingDateFrom() {
			return bookingDateFrom;
		}
		public void setBookingDateFrom(String bookingDateFrom) {
			this.bookingDateFrom = bookingDateFrom;
		}
		public String getBookingDateTo() {
			return bookingDateTo;
		}
		public void setBookingDateTo(String bookingDateTo) {
			this.bookingDateTo = bookingDateTo;
		}
		
		
		@Override
		public String toString() {
			return "AgencyTxnHistoryReqDTO [agentId=" + agentId + ", statusCode=" + statusCode + ", bookingDateFrom="
					+ bookingDateFrom + ", bookingDateTo=" + bookingDateTo + "]";
		}
		
		
		
		
		
	}

