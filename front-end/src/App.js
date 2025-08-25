import React, { useEffect, useState } from "react";
import api from "./services/api";

export default function App() {
  const [file, setFile] = useState(null);
  const [files, setFiles] = useState([]);
  const [selectedFileId, setSelectedFileId] = useState(null);
  const [rows, setRows] = useState([]);
  const [status, setStatus] = useState("");

  const fetchFiles = async () => {
    try {
      const res = await api.get("/files");
      setFiles(res.data);
    } catch (err) {
      console.error("Failed to fetch files:", err);
    }
  };

  const fetchRows = async (id) => {
    try {
      const res = await api.get(`/files/${id}/data`);
      setRows(res.data);
    } catch (err) {
      console.error("Failed to fetch rows:", err);
    }
  };

  useEffect(() => {
    fetchFiles();
  }, []);

  const handleUpload = async () => {
    if (!file) {
      setStatus("Please choose a file first.");
      return;
    }
    setStatus("Uploading...");
    const formData = new FormData();
    formData.append("file", file);

    try {
      await api.post("/files/upload", formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      setStatus("Upload successful! ✅");
      setFile(null);
      await fetchFiles();
    } catch (err) {
      setStatus("Upload failed: " + (err?.response?.data || err.message));
    }
  };

  const handleSelect = async (id) => {
    setSelectedFileId(id);
    setRows([]);
    await fetchRows(id);
  };

  return (
    <div style={{ maxWidth: 900, margin: "30px auto", fontFamily: "sans-serif" }}>
      <h1>QMandate — File Upload Demo</h1>

      {/* Step 1: Upload */}
      <div style={{ padding: 16, border: "1px solid #ddd", borderRadius: 8, marginBottom: 24 }}>
        <h3>1) Upload a CSV or TXT file</h3>
        <input type="file" onChange={(e) => setFile(e.target.files?.[0] || null)} style={{ marginRight: 12 }} />
        <button onClick={handleUpload}>Upload</button>
        {status && <p style={{ marginTop: 8 }}>{status}</p>}
      </div>

      {/* Step 2: Uploaded files */}
      <div style={{ padding: 16, border: "1px solid #ddd", borderRadius: 8, marginBottom: 24 }}>
        <h3>2) Uploaded files</h3>
        {files.length === 0 && <p>No files uploaded yet.</p>}
        <ul>
          {files.map((f) => (
            <li key={f.id} style={{ marginBottom: 6 }}>
              <button onClick={() => handleSelect(f.id)} style={{ marginRight: 8 }}>View rows</button>
              <button
                onClick={async () => {
                  try {
                    const res = await api.get(`/files/${f.id}/convert`, { responseType: "blob" });
                    const url = window.URL.createObjectURL(new Blob([res.data]));
                    const link = document.createElement("a");
                    link.href = url;
                    link.setAttribute("download", "converted_file.csv");
                    document.body.appendChild(link);
                    link.click();
                    link.parentNode.removeChild(link);
                  } catch (err) {
                    alert("Download failed: " + (err?.response?.data || err.message));
                  }
                }}
                style={{ marginRight: 8 }}
              >
                Convert & Download
              </button>
              {f.filename} — uploaded at {new Date(f.uploadDate).toLocaleString()}
            </li>
          ))}
        </ul>
      </div>

      {/* Step 3: Display rows */}
      {selectedFileId && (
        <div style={{ padding: 16, border: "1px solid #ddd", borderRadius: 8 }}>
          <h3>3) Stored & formatted rows for file #{selectedFileId}</h3>
          {rows.length === 0 ? (
            <p>Loading or no rows.</p>
          ) : (
            <div style={{ border: "1px solid #eee", borderRadius: 8, padding: 12, maxHeight: 300, overflow: "auto", background: "#fafafa", fontFamily: "ui-monospace, monospace", fontSize: 14, lineHeight: 1.45 }}>
              {rows.map((r) => <div key={r.id} style={{ marginBottom: 8 }}>{r.rowData}</div>)}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
