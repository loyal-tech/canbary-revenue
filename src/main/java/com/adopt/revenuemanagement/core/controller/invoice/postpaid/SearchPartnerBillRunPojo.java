package com.adopt.revenuemanagement.core.controller.invoice.postpaid;

import java.time.LocalDate;

public class SearchPartnerBillRunPojo {

	private Integer billrunid;
	
	private LocalDate billfromdate;
	
	private LocalDate billtodate;
	
	private String billrunstatus;

	public Integer getBillrunid() {
		return billrunid;
	}

	public void setBillrunid(Integer billrunid) {
		this.billrunid = billrunid;
	}

	public LocalDate getBillfromdate() {
		return billfromdate;
	}

	public void setBillfromdate(LocalDate billfromdate) {
		this.billfromdate = billfromdate;
	}

	public LocalDate getBilltodate() {
		return billtodate;
	}

	public void setBilltodate(LocalDate billtodate) {
		this.billtodate = billtodate;
	}

	public String getBillrunstatus() {
		return billrunstatus;
	}

	public void setBillrunstatus(String billrunstatus) {
		this.billrunstatus = billrunstatus;
	}
}
