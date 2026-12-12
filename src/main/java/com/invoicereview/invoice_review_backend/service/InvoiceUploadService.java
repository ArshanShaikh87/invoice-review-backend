
package com.invoicereview.invoice_review_backend.service;

import org.springframework.web.multipart.MultipartFile;

import com.invoicereview.invoice_review_backend.entity.Invoice;

public interface InvoiceUploadService {

    Invoice uploadInvoice(MultipartFile file);
}
