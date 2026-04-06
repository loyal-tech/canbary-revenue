package com.adopt.revenuemanagement.core.entity.debitdoc;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfomInvoiceDetails {


    ProformaDebitDocument profomaDebitDocument;
    List<ProfomaDebitDocumentDetail> profomaDebitDocDetails;
}
