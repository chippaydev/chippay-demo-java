package com.chippay.sdk;

/**
 * result of ApiV2.callCsvToFile
 * complete=true: the CSV ends with "#END,n", n equals the data rows, and the file has been renamed to filePath
 * complete=false: use message to find out why; a CSV response stays in filePath + ".part", please query again
 */
public class CsvFileResult {
    // http status
    private int status;
    // true when Content-Type is text/csv; false means a JSON error (see jsonBody)
    private boolean csv;
    // JSON error body when csv=false, e.g. {"code":8053,...}
    private String jsonBody;
    private boolean complete;
    // data rows in the file (header and the last #END/#ERROR line excluded)
    private long rowCount;
    // n of "#END,n", null when there is no #END
    private Long endCount;
    // reason when complete=false, e.g. "#ERROR,..." or the transfer error
    private String message;
    // filePath when complete, otherwise filePath + ".part" (null when csv=false)
    private String filePath;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public boolean isCsv() {
        return csv;
    }

    public void setCsv(boolean csv) {
        this.csv = csv;
    }

    public String getJsonBody() {
        return jsonBody;
    }

    public void setJsonBody(String jsonBody) {
        this.jsonBody = jsonBody;
    }

    public boolean isComplete() {
        return complete;
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

    public long getRowCount() {
        return rowCount;
    }

    public void setRowCount(long rowCount) {
        this.rowCount = rowCount;
    }

    public Long getEndCount() {
        return endCount;
    }

    public void setEndCount(Long endCount) {
        this.endCount = endCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public String toString() {
        return "CsvFileResult{status=" + status + ", csv=" + csv + ", complete=" + complete
                + ", rowCount=" + rowCount + ", endCount=" + endCount + ", message=" + message
                + ", filePath=" + filePath + ", jsonBody=" + jsonBody + "}";
    }
}
