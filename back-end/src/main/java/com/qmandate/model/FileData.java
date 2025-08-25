package com.qmandate.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "file_data")
public class FileData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_file_id", nullable = false)
    private UploadedFile uploadedFile;

    @Column(name = "chequesno")
    private String chequesno;

    @Column(name = "debit_date")
    private LocalDate debitDate;

    @Column(name = "chequeamount")
    private Double chequeamount;

    @Column(name = "agreementno")
    private String agreementno;

    @Column(name = "utility")
    private String utility;

    @Column(name = "Installment_Flag", length = 1)
    private String installmentFlag = "E";

    @Column(name = "ADM_Flg", length = 3)
    private String admFlg = "ADM";

    @Column(name = "debit_flg", length = 1)
    private String debitFlg = "D";

    @Column(name = "bank_code")
    private String bankCode;

    @Column(name = "Installment_Number")
    private Integer installmentNumber;

    // ---------------- Getters & Setters ----------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UploadedFile getUploadedFile() { return uploadedFile; }
    public void setUploadedFile(UploadedFile uploadedFile) { this.uploadedFile = uploadedFile; }

    public String getChequesno() { return chequesno; }
    public void setChequesno(String chequesno) { this.chequesno = chequesno; }

    public LocalDate getDebitDate() { return debitDate; }
    public void setDebitDate(LocalDate debitDate) { this.debitDate = debitDate; }

    public Double getChequeamount() { return chequeamount; }
    public void setChequeamount(Double chequeamount) { this.chequeamount = chequeamount; }

    public String getAgreementno() { return agreementno; }
    public void setAgreementno(String agreementno) { this.agreementno = agreementno; }

    public String getUtility() { return utility; }
    public void setUtility(String utility) { this.utility = utility; }

    public String getInstallmentFlag() { return installmentFlag; }
    public void setInstallmentFlag(String installmentFlag) { this.installmentFlag = installmentFlag; }

    public String getAdmFlg() { return admFlg; }
    public void setAdmFlg(String admFlg) { this.admFlg = admFlg; }

    public String getDebitFlg() { return debitFlg; }
    public void setDebitFlg(String debitFlg) { this.debitFlg = debitFlg; }

    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }

    public Integer getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(Integer installmentNumber) { this.installmentNumber = installmentNumber; }
}
