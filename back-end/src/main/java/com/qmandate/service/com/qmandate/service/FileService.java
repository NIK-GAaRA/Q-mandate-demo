package com.qmandate.service;

import com.qmandate.model.FileData;
import com.qmandate.model.UploadedFile;
import com.qmandate.repository.FileDataRepository;
import com.qmandate.repository.UploadedFileRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileService {

    private final UploadedFileRepository uploadedFileRepository;
    private final FileDataRepository fileDataRepository;

    public FileService(UploadedFileRepository uploadedFileRepository,
                       FileDataRepository fileDataRepository) {
        this.uploadedFileRepository = uploadedFileRepository;
        this.fileDataRepository = fileDataRepository;
    }

    // ---------------- Save uploaded file & parse txt ----------------
    public UploadedFile saveFileAndRows(MultipartFile file) throws Exception {
        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setFilename(file.getOriginalFilename());
        uploadedFile = uploadedFileRepository.save(uploadedFile);

        List<FileData> toSave = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                if (isFirstLine) {
                    // Skip header line
                    isFirstLine = false;
                    continue;
                }

                FileData fd = new FileData();
                fd.setUploadedFile(uploadedFile);

                // ---------------- Position-based mapping ----------------
                fd.setChequesno(getValue(line, 122, 134));      // client_ref
                fd.setChequeamount(parseDouble(getValue(line, 122, 134))); // Amount, using same number
                fd.setAgreementno(getValue(line, 215, 242));    // will split below
                String bankDetails = getValue(line, 215, 242);
                if (bankDetails.length() >= 23) {
                    fd.setUtility(bankDetails.substring(0, 17));          // HDFC00880000009837
                    fd.setAgreementno(bankDetails.substring(17));         // 1908456227
                }
                fd.setBankCode(getValue(line, 158, 181));
                fd.setInstallmentFlag("E");   // Hardcoded
                fd.setAdmFlg("ADM");          // Hardcoded
                fd.setDebitFlg("D");          // Hardcoded
                fd.setInstallmentNumber(null); // leave null for now
                fd.setDebitDate(LocalDate.now()); // System date

                toSave.add(fd);
            }
        }

        fileDataRepository.saveAll(toSave);
        return uploadedFile;
    }

    // ---------------- Fetch rows by file id ----------------
    public List<FileData> getFileRows(Long fileId) {
        return fileDataRepository.findByUploadedFile_Id(fileId);
    }

    // ---------------- Convert file to CSV ----------------
    public byte[] convertFileToCsv(Long fileId) {
        List<FileData> rows = fileDataRepository.findByUploadedFile_Id(fileId);
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append("chequesno,Installment_Flag,Installment_Number,debit_date,chequeamount,bank_code,agreementno,ADM_Flg,debit_flg,utility\n");

        for (FileData fd : rows) {
            sb.append(fd.getChequesno() != null ? fd.getChequesno() : "").append(",");
            sb.append(fd.getInstallmentFlag() != null ? fd.getInstallmentFlag() : "").append(",");
            sb.append(fd.getInstallmentNumber() != null ? fd.getInstallmentNumber() : "").append(",");
            sb.append(fd.getDebitDate() != null ? fd.getDebitDate() : "").append(",");
            sb.append(fd.getChequeamount() != null ? fd.getChequeamount() : "").append(",");
            sb.append(fd.getBankCode() != null ? fd.getBankCode() : "").append(",");
            sb.append(fd.getAgreementno() != null ? fd.getAgreementno() : "").append(",");
            sb.append(fd.getAdmFlg() != null ? fd.getAdmFlg() : "").append(",");
            sb.append(fd.getDebitFlg() != null ? fd.getDebitFlg() : "").append(",");
            sb.append(fd.getUtility() != null ? fd.getUtility() : "").append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // ---------------- Helper methods ----------------
    private String getValue(String line, int start, int end) {
        if (line.length() >= end) {
            return line.substring(start - 1, end).trim();
        } else if (line.length() >= start) {
            return line.substring(start - 1).trim();
        } else {
            return "";
        }
    }

    private Double parseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }
}
